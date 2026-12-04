package com.zhanglv.expense.domain

/** 分类记录：builtin 为 true 表示内置不可删。 */
data class CategoryRecord(
    val id: Long,
    val type: TxType,
    val name: String,
    val builtin: Boolean
)
