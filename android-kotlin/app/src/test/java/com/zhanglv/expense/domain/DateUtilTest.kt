package com.zhanglv.expense.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class DateUtilTest {

    @Test
    fun `严格解析零填充日期`() {
        assertEquals(LocalDate.of(2026, 12, 4), DateUtil.parseDate("2026-12-04"))
        assertEquals(LocalDate.of(2026, 12, 4), DateUtil.parseDate("  2026-12-04  "))
        assertEquals(LocalDate.of(2024, 2, 29), DateUtil.parseDate("2024-02-29"))
    }

    @Test
    fun `拒绝非零填充与非法日期`() {
        assertNull(DateUtil.parseDate(""))
        assertNull(DateUtil.parseDate("2026-1-5"))
        assertNull(DateUtil.parseDate("2026-12-4"))
        assertNull(DateUtil.parseDate("2026/12/04"))
        assertNull(DateUtil.parseDate("2026-13-01"))
        assertNull(DateUtil.parseDate("2026-02-30"))
        assertNull(DateUtil.parseDate("2023-02-29")) // 平年
        assertNull(DateUtil.parseDate("2026-12-04 10:00"))
        assertNull(DateUtil.parseDate("abc-def-ghi"))
    }

    @Test
    fun `格式化与解析往返一致`() {
        listOf("2026-12-04", "2024-02-29", "2000-01-01", "1999-12-31")
            .forEach { text ->
                val date = DateUtil.parseDate(text)
                requireNotNull(date) { "应能解析：$text" }
                assertEquals(text, DateUtil.formatDate(date))
            }
    }

    @Test
    fun `epochDay 往返一致`() {
        val date = LocalDate.of(2026, 12, 4)
        val epochDay = DateUtil.toEpochDay(date)
        assertEquals(date, DateUtil.fromEpochDay(epochDay))
    }

    @Test
    fun `月度首尾日与天数`() {
        assertEquals(LocalDate.of(2026, 12, 1), DateUtil.monthStart(2026, 12))
        assertEquals(LocalDate.of(2026, 12, 31), DateUtil.monthEnd(2026, 12))
        assertEquals(31, DateUtil.daysInMonth(2026, 12))

        assertEquals(LocalDate.of(2024, 2, 1), DateUtil.monthStart(2024, 2))
        assertEquals(LocalDate.of(2024, 2, 29), DateUtil.monthEnd(2024, 2)) // 闰年
        assertEquals(29, DateUtil.daysInMonth(2024, 2))

        assertEquals(LocalDate.of(2023, 2, 28), DateUtil.monthEnd(2023, 2)) // 平年
        assertEquals(28, DateUtil.daysInMonth(2023, 2))
    }

    @Test
    fun `跨年边界`() {
        assertEquals(LocalDate.of(2025, 12, 31), DateUtil.monthEnd(2025, 12))
        assertEquals(LocalDate.of(2026, 1, 1), DateUtil.monthStart(2026, 1))
        assertEquals(1L, DateUtil.toEpochDay(LocalDate.of(2026, 1, 1)) - DateUtil.toEpochDay(LocalDate.of(2025, 12, 31)))
    }
}
