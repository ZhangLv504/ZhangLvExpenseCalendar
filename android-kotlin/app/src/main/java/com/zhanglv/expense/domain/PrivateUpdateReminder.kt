package com.zhanglv.expense.domain

import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * 私密数据更新提醒规则：距上次更新满 7 天，且当前时间处于 10:00–20:00（不含 20:00）时提醒；
 * 其余时间恢复首页原有语句。
 */
object PrivateUpdateReminder {

    val WINDOW_START: LocalTime = LocalTime.of(10, 0)
    val WINDOW_END: LocalTime = LocalTime.of(20, 0)
    const val INTERVAL_DAYS = 7L
    private const val DAY_MS = 24L * 60 * 60 * 1000

    /** lastUpdatedMs 为最近一次私密记录更新时间；从未更新（null）不提醒。 */
    fun isDue(
        lastUpdatedMs: Long?,
        now: LocalDateTime,
        zone: ZoneId = ZoneId.systemDefault()
    ): Boolean {
        if (lastUpdatedMs == null) return false
        val time = now.toLocalTime()
        if (time.isBefore(WINDOW_START) || !time.isBefore(WINDOW_END)) return false
        val nowMs = now.atZone(zone).toInstant().toEpochMilli()
        return nowMs - lastUpdatedMs >= INTERVAL_DAYS * DAY_MS
    }
}
