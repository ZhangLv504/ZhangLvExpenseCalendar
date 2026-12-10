package com.zhanglv.expense.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

/**
 * 语音账单本地快速解析器。
 *
 * 保守原则：只在金额、收支方向、分类都明确且无复杂算术时跳过 LLM；
 * 任何歧义（多个价格、折扣/AA 混用、复杂日期、未匹配分类）都交给 LLM，避免静默错账。
 */
object VoiceFastParser {

    private val ARABIC_SUFFIX = Regex("""(\d+(?:\.\d{1,2})?)\s*(?:块钱|块|元|圆)""")
    private val ARABIC_PREFIX = Regex("""[¥￥]\s*(\d+(?:\.\d{1,2})?)""")
    private val BARE_NUMBER = Regex("""\d+(?:\.\d{1,2})?""")
    private val CHINESE_MONEY = Regex(
        """([零〇一二两三四五六七八九十百千万亿]+)(?:([块元圆])([零〇一二两三四五六七八九])?(?:[毛角])?([零〇一二两三四五六七八九])?分?)?"""
    )
    private val ISO_DATE = Regex("""\d{4}-\d{2}-\d{2}""")
    private val MONTH_DAY = Regex("""(\d{1,2})月(\d{1,2})[号日]""")
    private val CHINESE_MONTH_DAY = Regex("""([一二三四五六七八九十]{1,3})月([一二三四五六七八九十]{1,3})[号日]""")
    private val AA_PEOPLE = Regex("""((?:[二两三四五六七八九十]{1,3}|[0-9]{1,2}))\s*人\s*(?:AA|aa|Aa|平摊)""")
    private val AA_PERSON_NUMBER = Regex("""^\s*人\s*(?:AA|aa|Aa|平摊)""")
    private val HALF_PAY = Regex("""(?:我)?付(?:了)?一半|一人一半|对半""")
    private val UNSUPPORTED_DISCOUNT = Regex("""[一二三四五六七八九\d]+(?:\.[0-9]+)?折""")
    private val ADD_ARITHMETIC = Regex("""加(?!油)""")
    private val OUTGOING_RED_PACKET = Regex("""发红包|包红包|送红包|给.{0,8}红包""")
    private val ENTRY_SEPARATOR = Regex("""[。！？!?；;\r\n]+|(?<!\d)[，,]|[，,](?!\d)""")
    private val CONTINUATION = Regex("""然后|接着|另外|还有|且|以及|同样|分别|各花|各付|同一笔""")
    private val LINKED_AMOUNTS = Regex("""合计|总共|总计|共计|一共|一起|其中|套餐|实付|实际支付|应付|打折|折扣|说错|改成""")

    private val INCOME_KEYWORDS = listOf(
        "工资", "薪资", "奖金", "红包", "报销", "退款", "返现", "兼职", "收益", "利息", "分红", "收入", "收到"
    )
    private val EXPENSE_KEYWORDS = listOf(
        "买", "花", "付", "支出", "消费", "午饭", "早餐", "晚餐", "吃饭", "火锅", "奶茶",
        "咖啡", "打车", "地铁", "公交", "加油", "超市", "购物", "房租", "水电", "物业",
        "猫粮", "狗粮", "宠物", "外卖", "聚餐"
    )
    private val UNSUPPORTED_DATE_WORDS = listOf(
        "周", "星期", "礼拜", "上个月", "上月", "上个", "月底", "月初",
        "去年", "前年", "明年", "后年", "下个", "下月"
    )
    private val NO_UNIT_FOLLOW_BLOCKERS = setOf('月', '号', '日', '个', '件', '杯', '份', '人', '层', '货', '达', '点', '次', '天')

    private val CATEGORY_ALIASES: Map<TxType, List<Pair<String, List<String>>>> = mapOf(
        TxType.EXPENSE to listOf(
            "餐饮" to listOf("午饭", "早餐", "晚餐", "吃饭", "火锅", "奶茶", "咖啡", "外卖", "聚餐", "餐饮"),
            "交通" to listOf("打车", "滴滴", "出租", "地铁", "公交", "高铁", "机票", "加油", "交通"),
            "购物" to listOf("购物", "超市", "淘宝", "京东", "衣服", "日用品"),
            "居住" to listOf("房租", "水电", "物业", "燃气", "居住"),
            "宠物" to listOf("宠物", "猫粮", "狗粮", "猫砂", "宠物用品")
        ),
        TxType.INCOME to listOf(
            "工资" to listOf("工资", "薪资", "月薪"),
            "奖金" to listOf("奖金", "绩效"),
            "红包" to listOf("红包", "礼金"),
            "其他" to listOf("报销", "退款", "返现", "兼职", "收益", "利息", "分红")
        )
    )

    private data class AmountToken(
        val cents: Long,
        val start: Int,
        val end: Int,
        val hasCurrencyUnit: Boolean
    )

    /** 只有每段都能独立判定时才拆分。拿不准的整段交给模型保留上下文。 */
    fun parseIndependentEntries(
        rawText: String,
        today: LocalDate,
        categories: Map<TxType, List<VoiceCategoryOption>>
    ): List<VoiceFastResult>? {
        val parts = rawText.split(ENTRY_SEPARATOR).map(String::trim).filter(String::isNotEmpty)
        if (parts.isEmpty() || (parts.size > 1 && LINKED_AMOUNTS.containsMatchIn(rawText))) return null

        var currentDate = today
        return parts.map { part ->
            if (CONTINUATION.containsMatchIn(part) || hasAmbiguousAmounts(part)) return null
            val result = parse(part, today, categories)
            if (result.draft.amountCents == null) return null
            currentDate = result.explicitDate ?: currentDate
            val draft = result.draft
            val warnings = if (currentDate.isAfter(today) && result.explicitDate == null) {
                draft.warnings + "识别为未来日期（${DateUtil.formatDate(currentDate)}），请确认"
            } else {
                draft.warnings
            }
            result.copy(draft = draft.copy(date = currentDate, warnings = warnings))
        }
    }

    private fun hasAmbiguousAmounts(text: String): Boolean {
        val amounts = amountTokens(text, preferCurrencyUnit = false)
        val bareNumbers = bareNumberTokens(text)
        if (amounts.isEmpty()) return bareNumbers.size > 1
        if (amounts.size > 1) return true
        val amount = amounts.single()
        if (bareNumbers.any { number -> number.start >= amount.end || amount.start >= number.end }) return true

        // 后半句即使缺金额，也可能是另一笔，先留给模型检查。
        val tail = HALF_PAY.replace(text.substring(amount.end), "")
        return INCOME_KEYWORDS.any { it in tail } || EXPENSE_KEYWORDS.any { it in tail }
    }

    fun parse(
        rawText: String,
        today: LocalDate,
        categories: Map<TxType, List<VoiceCategoryOption>>
    ): VoiceFastResult {
        val text = rawText.trim()
        if (text.isEmpty()) {
            return VoiceFastResult(
                draft = VoiceDraft(rawText = rawText, note = "", warnings = listOf("未识别到有效语音，请重试")),
                explicitDate = null,
                highConfidence = false
            )
        }

        val complexArithmetic = hasComplexArithmetic(text)
        val unsupportedDate = UNSUPPORTED_DATE_WORDS.any { text.contains(it) }
        val amountCents = if (complexArithmetic || unsupportedDate) null else parseAmountCents(text)
        val inferredType = inferType(text)
        val type = inferredType ?: TxType.EXPENSE
        val category = inferCategory(text, type, categories)
        val inferredDate = if (unsupportedDate) null else inferDate(text, today)
        val date = inferredDate ?: today
        val warnings = buildWarnings(inferredType, amountCents, category, date, today)

        val draft = VoiceDraft(
            rawText = rawText,
            type = type,
            amountCents = amountCents,
            categoryName = category?.name,
            date = date,
            note = text,
            warnings = warnings
        )
        val highConfidence = amountCents != null && inferredType != null && category != null &&
            !complexArithmetic && !unsupportedDate
        return VoiceFastResult(draft, inferredDate, highConfidence)
    }

    private fun hasComplexArithmetic(text: String): Boolean {
        if (UNSUPPORTED_DISCOUNT.containsMatchIn(text)) return true
        if (listOf("每", "乘", "再", "满").any { text.contains(it) }) return true
        if (ADD_ARITHMETIC.containsMatchIn(text)) return true

        val hasHalf = HALF_PAY.containsMatchIn(text)
        val hasAa = AA_PEOPLE.containsMatchIn(text)
        val hasReduce = text.contains('减') || text.contains("券")
        val hasTotal = text.contains("共")
        return (hasReduce && (hasHalf || hasAa || hasTotal)) ||
            (hasHalf && (hasAa || hasReduce)) ||
            (hasAa && (hasHalf || hasReduce || hasTotal))
    }

    private fun parseAmountCents(text: String): Long? {
        var tokens = amountTokens(text)
        val needsArithmeticNumbers = AA_PEOPLE.containsMatchIn(text) ||
            HALF_PAY.containsMatchIn(text) ||
            text.contains('减')
        if (tokens.isEmpty() && needsArithmeticNumbers) {
            tokens = bareNumberTokens(text)
        }
        if (tokens.isEmpty() || tokens.size > 1) return null

        if (HALF_PAY.containsMatchIn(text)) {
            return divideToCents(tokens.first().cents, 2)
        }
        val aaMatch = AA_PEOPLE.find(text)
        if (aaMatch != null) {
            val people = parseCount(aaMatch.groupValues[1]) ?: return null
            return divideToCents(tokens.first().cents, people)
        }
        if (text.contains('减') || text.contains("券")) return null
        return tokens.first().cents
    }

    private fun bareNumberTokens(text: String): List<AmountToken> {
        val dateRanges = buildList {
            addAll(ISO_DATE.findAll(text).map { it.range })
            addAll(MONTH_DAY.findAll(text).map { it.range })
        }
        return BARE_NUMBER.findAll(text).mapNotNull { match ->
            if (dateRanges.any { range -> match.range.first <= range.last && range.first <= match.range.last }) {
                return@mapNotNull null
            }
            val tail = text.substring(match.range.last + 1)
            if (AA_PERSON_NUMBER.containsMatchIn(tail)) return@mapNotNull null

            val cents = Money.parse(match.value)
            if (cents != null && cents > 0L) {
                AmountToken(cents, match.range.first, match.range.last + 1, hasCurrencyUnit = false)
            } else {
                null
            }
        }.toList()
    }

    private fun amountTokens(text: String, preferCurrencyUnit: Boolean = true): List<AmountToken> {
        val raw = mutableListOf<AmountToken>()

        ARABIC_SUFFIX.findAll(text).forEach { match ->
            val cents = Money.parse(match.groupValues[1])
            if (cents != null && cents > 0L) {
                raw += AmountToken(cents, match.range.first, match.range.last + 1, hasCurrencyUnit = true)
            }
        }
        ARABIC_PREFIX.findAll(text).forEach { match ->
            val cents = Money.parse(match.groupValues[1])
            if (cents != null && cents > 0L) {
                raw += AmountToken(cents, match.range.first, match.range.last + 1, hasCurrencyUnit = true)
            }
        }
        CHINESE_MONEY.findAll(text).forEach { match ->
            val intText = match.groupValues[1]
            val unit = match.groupValues[2]
            val jiao = match.groupValues[3]
            val fen = match.groupValues[4]
            val hasCurrencyUnit = unit.isNotEmpty() || jiao.isNotEmpty() || fen.isNotEmpty()
            if (!hasCurrencyUnit && !isPlausibleBareChineseNumber(text, intText, match.range)) {
                return@forEach
            }

            val integer = chineseIntegerToLong(intText) ?: return@forEach
            var cents = integer * 100L
            if (jiao.isNotEmpty()) cents += digitOf(jiao[0])!! * 10L
            if (fen.isNotEmpty()) cents += digitOf(fen[0])!!
            if (cents > 0L) {
                raw += AmountToken(cents, match.range.first, match.range.last + 1, hasCurrencyUnit)
            }
        }

        val hasUnitAmount = raw.any { it.hasCurrencyUnit }
        val candidates = if (preferCurrencyUnit && hasUnitAmount) raw.filter { it.hasCurrencyUnit } else raw
        val sorted = candidates.sortedWith(compareBy<AmountToken> { it.start }.thenByDescending { it.end })
        val result = mutableListOf<AmountToken>()
        for (token in sorted) {
            if (result.none { token.start < it.end && it.start < token.end }) {
                result += token
            }
        }
        return result
    }

    private fun isPlausibleBareChineseNumber(text: String, intText: String, range: IntRange): Boolean {
        if (intText.length < 2) return false
        if (intText.first() in setOf('百', '千', '万', '亿')) return false
        val before = text.getOrNull(range.first - 1)
        val after = text.getOrNull(range.last + 1)
        if (before == '双' || before == '第') return false
        if (after in NO_UNIT_FOLLOW_BLOCKERS) return false
        return true
    }

    /** 标准中文整数解析：末尾省略单位的数字按上一单位缩放，不在读到数字时提前乘。 */
    private fun chineseIntegerToLong(text: String): Long? {
        if (text.isEmpty()) return null
        var total = 0L
        var section = 0L
        var current = 0L
        var lastUnitValue: Long? = null
        var previousWasUnit = false
        var trailingAfterUnit = false
        var lastWasNonZeroDigit = false

        for (ch in text) {
            val digit = digitOf(ch)
            if (digit != null) {
                if (digit != 0 && lastWasNonZeroDigit) return null
                current = digit.toLong()
                trailingAfterUnit = previousWasUnit
                previousWasUnit = false
                lastWasNonZeroDigit = digit != 0
                continue
            }
            val unit = unitOf(ch) ?: return null
            lastWasNonZeroDigit = false
            when (unit) {
                10L -> {
                    section += (current.takeIf { it != 0L } ?: 1L) * 10L
                    current = 0L
                }
                100L -> {
                    section += (current.takeIf { it != 0L } ?: 1L) * 100L
                    current = 0L
                }
                1000L -> {
                    section += (current.takeIf { it != 0L } ?: 1L) * 1000L
                    current = 0L
                }
                10_000L -> {
                    total += (section + current) * 10_000L
                    section = 0L
                    current = 0L
                }
                100_000_000L -> {
                    total += (section + current) * 100_000_000L
                    section = 0L
                    current = 0L
                }
                else -> return null
            }
            lastUnitValue = unit
            previousWasUnit = true
            trailingAfterUnit = false
        }

        if (trailingAfterUnit && lastUnitValue != null) {
            current *= lastUnitValue / 10L
        }
        return total + section + current
    }

    private fun digitOf(ch: Char): Int? = when (ch) {
        '零', '〇' -> 0
        '一' -> 1
        '二', '两' -> 2
        '三' -> 3
        '四' -> 4
        '五' -> 5
        '六' -> 6
        '七' -> 7
        '八' -> 8
        '九' -> 9
        else -> null
    }

    private fun unitOf(ch: Char): Long? = when (ch) {
        '十' -> 10L
        '百' -> 100L
        '千' -> 1000L
        '万' -> 10_000L
        '亿' -> 100_000_000L
        else -> null
    }

    private fun parseCount(text: String): Long? {
        val value = text.toLongOrNull()
        if (value != null) return value.takeIf { it > 0L }
        return chineseIntegerToLong(text)?.takeIf { it > 0L }
    }

    private fun divideToCents(cents: Long, divisor: Long): Long? {
        if (divisor <= 0L) return null
        val divided = runCatching<BigDecimal> {
            BigDecimal.valueOf(cents).divide(BigDecimal.valueOf(divisor), 0, RoundingMode.HALF_UP)
        }.getOrNull() ?: return null
        return runCatching { divided.longValueExact() }.getOrNull()?.takeIf { it > 0L }
    }

    private fun inferType(text: String): TxType? {
        if (OUTGOING_RED_PACKET.containsMatchIn(text)) return TxType.EXPENSE
        if (INCOME_KEYWORDS.any { text.contains(it) }) return TxType.INCOME
        if (EXPENSE_KEYWORDS.any { text.contains(it) }) return TxType.EXPENSE
        return null
    }

    private fun inferCategory(
        text: String,
        type: TxType,
        categories: Map<TxType, List<VoiceCategoryOption>>
    ): VoiceCategoryOption? {
        val candidates = categories[type].orEmpty()
        candidates.firstOrNull { text.contains(it.name) }?.let { return it }

        val aliases = CATEGORY_ALIASES[type].orEmpty()
            .sortedByDescending { entry -> entry.second.maxOf { it.length } }
        for ((canonical, keywords) in aliases) {
            if (keywords.any { text.contains(it) }) {
                candidates.firstOrNull { it.name == canonical || it.name.contains(canonical) }
                    ?.let { return it }
            }
        }
        return null
    }

    private fun inferDate(text: String, today: LocalDate): LocalDate? {
        ISO_DATE.find(text)?.value?.let { DateUtil.parseDate(it) }?.let { return it }

        MONTH_DAY.find(text)?.let { match ->
            val month = match.groupValues[1].toIntOrNull()
            val day = match.groupValues[2].toIntOrNull()
            if (month != null && day != null) {
                runCatching { LocalDate.of(today.year, month, day) }.getOrNull()?.let { return it }
            }
        }

        CHINESE_MONTH_DAY.find(text)?.let { match ->
            val monthValue = chineseIntegerToLong(match.groupValues[1])
            val dayValue = chineseIntegerToLong(match.groupValues[2])
            val month = monthValue?.takeIf { it in 1..12 }?.toInt()
            val day = dayValue?.takeIf { it in 1..31 }?.toInt()
            if (month != null && day != null) {
                runCatching { LocalDate.of(today.year, month, day) }.getOrNull()?.let { return it }
            }
        }

        val offsetDays = when {
            text.contains("大前天") -> -3L
            text.contains("前天") -> -2L
            text.contains("昨天") || text.contains("昨晚") -> -1L
            text.contains("今天") || text.contains("刚才") || text.contains("刚") -> 0L
            text.contains("后天") -> 2L
            text.contains("明天") -> 1L
            else -> null
        }
        return offsetDays?.let { today.plusDays(it) }
    }

    private fun buildWarnings(
        inferredType: TxType?,
        amountCents: Long?,
        category: VoiceCategoryOption?,
        date: LocalDate?,
        today: LocalDate
    ): List<String> = buildList {
        if (inferredType == null) add("未能确定收支类型，默认按支出处理")
        if (amountCents == null) add("未能确定有效金额，请手动输入")
        if (category == null) add("未匹配到分类，请手动选择")
        if (date != null && date.isAfter(today)) {
            add("识别为未来日期（${DateUtil.formatDate(date)}），请确认")
        }
    }
}
