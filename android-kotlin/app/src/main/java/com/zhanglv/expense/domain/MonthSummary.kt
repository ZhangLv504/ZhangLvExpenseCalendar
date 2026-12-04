package com.zhanglv.expense.domain

/** 月度收支汇总，金额单位：分。 */
data class MonthSummary(
    val incomeCents: Long = 0,
    val expenseCents: Long = 0,
    val count: Int = 0
)
