package com.zhanglv.expense.domain

/** 账目类型：0 支出 / 1 收入（与数据库存储值一致）。 */
enum class TxType(val code: Int) {
    EXPENSE(0),
    INCOME(1);

    companion object {
        fun fromCode(code: Int): TxType? = entries.firstOrNull { it.code == code }
    }
}
