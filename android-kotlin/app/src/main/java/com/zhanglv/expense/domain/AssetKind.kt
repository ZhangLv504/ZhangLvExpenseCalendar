package com.zhanglv.expense.domain

/** 私密记录类型：0 资产（存款等）/ 1 负债（房贷、欠款等）。 */
enum class AssetKind(val code: Int) {
    ASSET(0),
    LIABILITY(1);

    companion object {
        fun fromCode(code: Int): AssetKind? = entries.firstOrNull { it.code == code }
    }
}
