package com.zhanglv.expense.domain

import java.time.LocalDate

data class NewTransaction(
    val type: TxType,
    val amountCents: Long,
    val categoryId: Long,
    val note: String,
    val date: LocalDate
)
