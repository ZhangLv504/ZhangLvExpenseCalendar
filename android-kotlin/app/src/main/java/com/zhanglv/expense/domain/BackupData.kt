package com.zhanglv.expense.domain

/** 备份文件中的分类记录，id 为备份内自增标识（非数据库自增）。 */
data class BackupCategory(
    val id: Long,
    val type: Int,
    val name: String,
    val builtin: Boolean,
    val sortOrder: Int
)

/** 备份文件中的账目记录，金额单位：分。 */
data class BackupTransaction(
    val id: Long,
    val type: Int,
    val amountCents: Long,
    val categoryId: Long,
    val categoryName: String,
    val note: String,
    val dateEpochDay: Long,
    val createdMs: Long
)

/** 备份文件中的预算记录，金额单位：分。 */
data class BackupBudget(
    val year: Int,
    val month: Int,
    val type: Int,
    val amountCents: Long
)

data class BackupData(
    val categories: List<BackupCategory>,
    val transactions: List<BackupTransaction>,
    val budgets: List<BackupBudget>
)
