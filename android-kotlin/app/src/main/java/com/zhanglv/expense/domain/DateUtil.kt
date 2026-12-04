package com.zhanglv.expense.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.TemporalAdjusters

/**
 * 账目日期工具：录入与展示统一为 "yyyy-MM-dd"（年月日，无时分），
 * 存储统一为 epochDay（LocalDate.toEpochDay），彻底避免时区与毫秒边界问题。
 */
object DateUtil {

    private val STRICT_DATE = Regex("""\d{4}-\d{2}-\d{2}""")

    /** 严格日期解析：仅接受零填充的 yyyy-MM-dd，空串/非法日期返回 null。 */
    fun parseDate(text: String): LocalDate? {
        val s = text.trim()
        if (!STRICT_DATE.matches(s)) return null
        return try {
            LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (e: DateTimeParseException) {
            null
        }
    }

    /** 格式化为 "yyyy-MM-dd"（零填充）。 */
    fun formatDate(date: LocalDate): String = date.format(DateTimeFormatter.ISO_LOCAL_DATE)

    fun toEpochDay(date: LocalDate): Long = date.toEpochDay()

    fun fromEpochDay(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)

    /** 指定年月的第一天。 */
    fun monthStart(year: Int, month: Int): LocalDate = LocalDate.of(year, month, 1)

    /** 指定年月的最后一天（自动处理闰年）。 */
    fun monthEnd(year: Int, month: Int): LocalDate =
        monthStart(year, month).with(TemporalAdjusters.lastDayOfMonth())

    /** 指定年月的天数。 */
    fun daysInMonth(year: Int, month: Int): Int = YearMonth.of(year, month).lengthOfMonth()
}
