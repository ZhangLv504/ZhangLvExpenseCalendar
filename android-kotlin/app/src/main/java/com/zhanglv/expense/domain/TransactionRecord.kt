package com.zhanglv.expense.domain

import java.time.LocalDate

/** 一条账目记录，金额单位为分。 */
data class TransactionRecord(
    val id: Long,
    val type: TxType,
    val amountCents: Long,
    val categoryId: Long,
    val categoryName: String,
    val note: String,
    val date: LocalDate,
    val createdMs: Long
) {
    /** 元字符串，固定两位小数，例如 "12.34"。 */
    val amountText: String get() = Money.format(amountCents)

    /** 带收支符号的展示文本，支出为负、收入为正。 */
    val signedAmountText: String
        get() = (if (type == TxType.EXPENSE) "-" else "+") + amountText
}
