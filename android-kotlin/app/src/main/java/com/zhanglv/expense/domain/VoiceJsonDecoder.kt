package com.zhanglv.expense.domain

import org.json.JSONObject
import org.json.JSONTokener
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/**
 * 紧凑 schema 的 Prompt 构建与 LLM 响应解码器。
 * 金额严格通过 Money.parse() 转为 Long 分，分类严格按账本 ID 白名单校验。
 */
object VoiceJsonDecoder {

    private val THINK_BLOCK = Regex("<think>[\\s\\S]*?</think>", RegexOption.IGNORE_CASE)
    private val CODE_FENCE_OPEN = Regex("^```(?:json)?\\s*", RegexOption.IGNORE_CASE)
    private val CODE_FENCE_CLOSE = Regex("\\s*```$")
    private val CURRENCY_CHARS = Regex("[\\s,，¥￥元块钱+]")

    fun buildCompactSystemPrompt(
        today: LocalDate,
        categories: Map<TxType, List<VoiceCategoryOption>>
    ): String {
        val weekday = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.CHINA)
        val expenseList = categories[TxType.EXPENSE].orEmpty()
            .joinToString(" ") { "${it.id}:${it.name}" }
        val incomeList = categories[TxType.INCOME].orEmpty()
            .joinToString(" ") { "${it.id}:${it.name}" }
        return buildString {
            append("抽取原文中所有独立账目，按原文顺序输出；今天=${DateUtil.formatDate(today)}（$weekday）。\n")
            append("分类仅用id：E:$expenseList|I:$incomeList\n")
            append("只输出JSON对象 {\"items\":[{\"t\":\"e\",\"a\":\"12.00\",\"c\":null,\"d\":null,\"n\":\"午饭\"}]}。")
            append("每笔独立填写t=e/i或null、a=个人金额元（两位小数或null）、c=id或null、d=yyyy-MM-dd或null、n=简短事由。\n")
            append("一次消费的单价、数量、折扣、满减、AA、总价都属于同一笔，只记最终个人金额；算不清a=null。")
            append("独立收支分别列出；金额不明也保留该笔；合计不另记。共享日期按语义应用，未提及日期可填null。")
            append("无账目返回{\"items\":[]}，不要编造。")
        }
    }

    /** 整批解码，结构不完整时由调用端保留原文并提示重试。 */
    fun decodeBatch(
        rawText: String,
        llmContent: String,
        today: LocalDate,
        categories: Map<TxType, List<VoiceCategoryOption>>
    ): VoiceDraftBatch {
        val cleaned = cleanResponse(llmContent)
        val items = runCatching {
            val reader = JSONTokener(cleaned)
            val root = reader.nextValue() as? JSONObject
            if (reader.nextClean() == '\u0000') root?.optJSONArray("items") else null
        }.getOrNull() ?: throw IllegalStateException("未能完整解析账单，可重试或按原文填入")
        check(items.length() > 0) { "未识别到可记账的内容，可重试或按原文填入" }

        val drafts = List(items.length()) { index ->
            val row = items.optJSONObject(index)
                ?: throw IllegalStateException("第 ${index + 1} 笔解析不完整，可重试或按原文填入")
            check(row.length() > 0) { "第 ${index + 1} 笔解析不完整，可重试或按原文填入" }
            decodeRow(rawText, row, today, categories, keepOriginalNote = items.length() == 1)
        }
        return VoiceDraftBatch(rawText, drafts)
    }

    private fun decodeRow(
        rawText: String,
        obj: JSONObject,
        today: LocalDate,
        categories: Map<TxType, List<VoiceCategoryOption>>,
        keepOriginalNote: Boolean
    ): VoiceDraft {
        val fallbackNote = rawText.trim()
        val rawType = (obj.opt("t") ?: obj.opt("type"))?.takeUnless { it == JSONObject.NULL }
            ?.toString()?.trim()?.lowercase(Locale.US).orEmpty()
        val typeKnown = rawType in setOf("e", "i", "expense", "income")
        val type = when (rawType) {
            "i", "income" -> TxType.INCOME
            else -> TxType.EXPENSE
        }

        val amountCents = parseAmountCents(obj.opt("a") ?: obj.opt("amount_yuan"))
        val category = findCategoryFromJson(obj, categories, type)

        val rawDate = (obj.opt("d") ?: obj.opt("date"))?.takeUnless { it == JSONObject.NULL }
            ?.toString()?.trim().orEmpty()
        val parsedDate = DateUtil.parseDate(rawDate)
        val date = parsedDate ?: today

        val jsonNote = (obj.opt("n") ?: obj.opt("note"))?.takeUnless { it == JSONObject.NULL }
            ?.toString()?.trim().orEmpty()
        val note = if (keepOriginalNote && (jsonNote.isEmpty() || amountCents == null)) fallbackNote else jsonNote

        val warnings = mutableListOf<String>()
        if (!typeKnown) warnings.add("未能确定收支类型，默认按支出处理")
        if (amountCents == null) warnings.add("未能确定有效金额，请手动输入")
        if (category == null) warnings.add("未匹配到分类，请手动选择")
        if (rawDate.isNotEmpty() && parsedDate == null) warnings.add("日期无效，已暂填今天，请核对")
        if (date.isAfter(today)) {
            warnings.add("识别为未来日期（${DateUtil.formatDate(date)}），请确认")
        }

        return VoiceDraft(
            rawText = rawText,
            type = type,
            amountCents = amountCents,
            categoryName = category?.name,
            date = date,
            note = note,
            warnings = warnings
        )
    }

    private fun findCategoryById(
        categories: Map<TxType, List<VoiceCategoryOption>>,
        type: TxType,
        id: Long
    ): VoiceCategoryOption? = categories[type].orEmpty().firstOrNull { it.id == id }

    private fun findCategoryFromJson(
        obj: JSONObject,
        categories: Map<TxType, List<VoiceCategoryOption>>,
        type: TxType
    ): VoiceCategoryOption? {
        val id = parseLong(obj.opt("c"))
        if (id != null) {
            findCategoryById(categories, type, id)?.let { return it }
        }
        val name = obj.opt("category")?.takeUnless { it == JSONObject.NULL }?.toString()?.trim().orEmpty()
        return categories[type].orEmpty().firstOrNull { it.name == name }
    }

    private fun parseLong(value: Any?): Long? = when (value) {
        null -> null
        is Number -> value.toString().trim().toLongOrNull()
        else -> value.toString().trim().toLongOrNull()
    }

    private fun cleanResponse(content: String): String {
        val withoutThinking = THINK_BLOCK.replace(content, "").trim()
        val withoutOpener = CODE_FENCE_OPEN.replace(withoutThinking, "")
        return CODE_FENCE_CLOSE.replace(withoutOpener, "").trim()
    }

    private fun parseAmountCents(rawValue: Any?): Long? {
        if (rawValue == null || rawValue == JSONObject.NULL) return null
        val text = when (rawValue) {
            is Number -> runCatching { BigDecimal(rawValue.toString()).toPlainString() }.getOrNull() ?: return null
            else -> rawValue.toString()
        }.trim()
        if (text.isEmpty() || text.equals("null", ignoreCase = true)) return null
        val normalized = CURRENCY_CHARS.replace(text, "")
        val cents = Money.parse(normalized) ?: return null
        return cents.takeIf { it > 0L }
    }
}
