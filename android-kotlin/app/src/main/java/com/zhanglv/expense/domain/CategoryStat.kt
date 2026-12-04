package com.zhanglv.expense.domain

/** 分类月度汇总，金额单位为分；percent 为该分类占同类型本月合计的整数百分比。 */
data class CategoryStat(
    val name: String,
    val totalCents: Long,
    val count: Int,
    val percent: Int
) {
    val amountText: String get() = Money.format(totalCents)
}
