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

/** 备份文件中的私密记录（schema >= 2；kind 自 schema 3 起），金额单位：分。 */
data class BackupAsset(
    val id: Long,
    val label: String,
    val amountCents: Long,
    val note: String,
    val createdMs: Long,
    val updatedMs: Long,
    /** 0 资产 / 1 负债；旧备份缺省为资产。 */
    val kind: Int = 0
)

/** 备份文件中的账目凭证图片（schema>=4），bytesBase64 为压缩后的 JPEG 内容。 */
data class BackupReceipt(
    val id: Long,
    val transactionId: Long,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val createdMs: Long,
    val bytesBase64: String
)

data class BackupData(
    val categories: List<BackupCategory>,
    val transactions: List<BackupTransaction>,
    val budgets: List<BackupBudget>,
    /** 旧版（schema=1）备份没有资产数据，解析时为空列表。 */
    val assets: List<BackupAsset> = emptyList(),
    /** 旧版（schema<4）备份没有凭证图片，解析时为空列表。 */
    val receipts: List<BackupReceipt> = emptyList()
)
