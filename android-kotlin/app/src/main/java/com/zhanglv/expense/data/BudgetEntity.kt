package com.zhanglv.expense.data

import androidx.room.ColumnInfo
import androidx.room.Entity

/** 月度预算：按 (year, month, type) 唯一，金额单位为分。 */
@Entity(
    tableName = "budgets",
    primaryKeys = ["year", "month", "type"]
)
data class BudgetEntity(
    @ColumnInfo(name = "year")
    val year: Int,

    @ColumnInfo(name = "month")
    val month: Int,

    @ColumnInfo(name = "type")
    val type: Int,

    @ColumnInfo(name = "amount_cents")
    val amountCents: Long
)
