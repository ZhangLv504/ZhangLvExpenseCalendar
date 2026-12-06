package com.zhanglv.expense.domain

/** 一项私密财产记录（资产或负债），金额单位为分。 */
data class AssetRecord(
    val id: Long,
    val kind: AssetKind,
    val label: String,
    val amountCents: Long,
    val note: String,
    val updatedMs: Long
) {
    /** 元字符串，固定两位小数，例如 "12345.67"。 */
    val amountText: String get() = Money.format(amountCents)
}
