package com.zhanglv.expense.domain

/** 月度收支点，单位：分，用于近 N 月趋势图。 */
data class MonthPoint(
    val year: Int,
    val month: Int,
    val incomeCents: Long,
    val expenseCents: Long
) {
    val label: String get() = "${month}月"
}
