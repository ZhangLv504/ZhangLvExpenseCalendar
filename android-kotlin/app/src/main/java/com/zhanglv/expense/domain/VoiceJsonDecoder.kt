package com.zhanglv.expense.domain

import org.json.JSONObject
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

    /**
     * 紧凑 prompt：分类用 `id:名` 展示但只让模型输出 ID，字段名缩短，已知字段不再让模型重复输出。
     */
    fun buildCompactSystemPrompt(
        today: LocalDate,
        categories: Map<TxType, List<VoiceCategoryOption>>,
        hints: VoiceDraftHints = VoiceDraftHints()
    ): String {
        val weekday = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.CHINA)
        val expenseList = categories[TxType.EXPENSE].orEmpty()
            .joinToString(" ") { "${it.id}:${it.name}" }
        val incomeList = categories[TxType.INCOME].orEmpty()
            .joinToString(" ") { "${it.id}:${it.name}" }
        val known = buildList {
            hints.type?.let { add("t=${if (it == TxType.EXPENSE) "e" else "i"}") }
            hints.amountCents?.let { add("a=${Money.format(it)}") }
            hints.categoryId?.let { add("c=$it") }
            hints.date?.let { add("d=${DateUtil.formatDate(it)}") }
        }.joinToString(" ")

        return buildString {
            append("抽取账单；今天=${DateUtil.formatDate(today)}（$weekday）；只输出JSON，不要解释。\n")
            append("分类仅用id：E:$expenseList|I:$incomeList\n")
            append("输出键：t=e/i；a=个人实付元(两位小数或null)；c=id或null；d=yyyy-MM-dd或null；n<=12字或null。\n")
            append("算术：折扣/满减/AA/每件×数量必须算最终实付并在n简述；算不清a=null。\n")
            append("只补未知字段；已知字段不可改。\n")
            if (known.isNotEmpty()) append("已知：$known\n")
        }
    }

    /** 解码紧凑 schema；仍容忍旧字段名与模型包裹的代码块。hints 中已确定字段始终优先。 */
    fun decodeCompact(
        rawText: String,
        llmContent: String,
        today: LocalDate,
        categories: Map<TxType, List<VoiceCategoryOption>>,
        hints: VoiceDraftHints = VoiceDraftHints()
    ): VoiceDraft {
        val fallbackNote = rawText.trim()
        val jsonSlice = extractJsonObject(llmContent)
            ?: return compactFallback(rawText, fallbackNote, today, categories, hints, "未能自动解析语音内容，请手动核对")
        val obj = runCatching { JSONObject(jsonSlice) }.getOrNull()
            ?: return compactFallback(
                rawText, fallbackNote, today, categories, hints, "未能自动解析语音内容，请手动核对"
            )

        val rawType = (obj.opt("t") ?: obj.opt("type"))?.takeUnless { it == JSONObject.NULL }
            ?.toString()?.trim()?.lowercase(Locale.US).orEmpty()
        val typeKnown = hints.type != null || rawType in setOf("e", "i", "expense", "income")
        val type = hints.type ?: when (rawType) {
            "i", "income" -> TxType.INCOME
            else -> TxType.EXPENSE
        }

        val amountCents = hints.amountCents
            ?: parseAmountCents(obj.opt("a") ?: obj.opt("amount_yuan"))
        val category = hints.categoryId?.let { findCategoryById(categories, type, it) }
            ?: findCategoryFromJson(obj, categories, type)

        val parsedDate = hints.date ?: run {
            val rawDate = (obj.opt("d") ?: obj.opt("date"))?.takeUnless { it == JSONObject.NULL }
                ?.toString()?.trim().orEmpty()
            rawDate.takeIf { it.isNotEmpty() }?.let { DateUtil.parseDate(it) }
        }
        val date = parsedDate ?: today

        val jsonNote = (obj.opt("n") ?: obj.opt("note"))?.takeUnless { it == JSONObject.NULL }
            ?.toString()?.trim().orEmpty()
        val note = if (jsonNote.isBlank() || amountCents == null) {
            fallbackNote.ifEmpty { jsonNote }
        } else {
            jsonNote
        }

        val warnings = mutableListOf<String>()
        if (!typeKnown) warnings.add("未能确定收支类型，默认按支出处理")
        if (amountCents == null) warnings.add("未能确定有效金额，请手动输入")
        if (category == null) warnings.add("未匹配到分类，请手动选择")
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

    private fun compactFallback(
        rawText: String,
        fallbackNote: String,
        today: LocalDate,
        categories: Map<TxType, List<VoiceCategoryOption>>,
        hints: VoiceDraftHints,
        message: String
    ): VoiceDraft {
        val type = hints.type ?: TxType.EXPENSE
        return VoiceDraft(
            rawText = rawText,
            type = type,
            amountCents = hints.amountCents,
            categoryName = hints.categoryId?.let { findCategoryById(categories, type, it)?.name },
            date = hints.date ?: today,
            note = fallbackNote,
            warnings = listOf(message)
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

    private fun extractJsonObject(llmContent: String): String? {
        var cleaned = THINK_BLOCK.replace(llmContent, "").trim()
        cleaned = CODE_FENCE_OPEN.replace(cleaned, "").trim()
        cleaned = CODE_FENCE_CLOSE.replace(cleaned, "").trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        return cleaned.substring(start, end + 1)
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
