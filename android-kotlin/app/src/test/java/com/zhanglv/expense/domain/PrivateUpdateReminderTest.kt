package com.zhanglv.expense.domain

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivateUpdateReminderTest {

    private val zone: ZoneId = ZoneOffset.UTC
    private val now = LocalDateTime.of(2026, 12, 6, 15, 0)

    private fun msOf(time: LocalDateTime): Long =
        time.atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `从未更新时不提醒`() {
        assertFalse(PrivateUpdateReminder.isDue(null, now, zone))
    }

    @Test
    fun `满七天的窗口内提醒`() {
        val last = msOf(now.minusDays(7))
        assertTrue(PrivateUpdateReminder.isDue(last, now, zone))
    }

    @Test
    fun `不足七天不提醒`() {
        val last = msOf(now.minusDays(6).minusHours(23))
        assertFalse(PrivateUpdateReminder.isDue(last, now, zone))
    }

    @Test
    fun `窗口外恢复原语句`() {
        val last = msOf(now.minusDays(30))
        assertFalse(PrivateUpdateReminder.isDue(last, now.withHour(9).withMinute(59), zone))
        assertFalse(PrivateUpdateReminder.isDue(last, now.withHour(20).withMinute(0), zone))
        assertTrue(PrivateUpdateReminder.isDue(last, now.withHour(10).withMinute(0), zone))
        assertTrue(PrivateUpdateReminder.isDue(last, now.withHour(19).withMinute(59), zone))
    }
}
