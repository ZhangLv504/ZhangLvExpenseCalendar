package com.zhanglv.expense.domain

/** 账目凭证图片元数据；图片实体存放在应用私有目录，不直接写入 Room。 */
data class ReceiptRecord(
    val id: Long = 0,
    val transactionId: Long,
    val fileName: String,
    val mimeType: String = "image/jpeg",
    val sizeBytes: Long,
    val createdMs: Long
)
