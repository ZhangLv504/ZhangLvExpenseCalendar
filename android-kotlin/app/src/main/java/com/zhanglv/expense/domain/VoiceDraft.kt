package com.zhanglv.expense.domain

import java.time.LocalDate

/** 语音识别并解析后生成的账单草稿（仅内存态，不入库）。 */
data class VoiceDraft(
    val rawText: String,
    val type: TxType = TxType.EXPENSE,
    val amountCents: Long? = null,
    val categoryName: String? = null,
    val date: LocalDate? = null,
    val note: String = "",
    val warnings: List<String> = emptyList()
)

/** 传给 LLM 的分类白名单条目：用 ID 代替中文分类名，缩短输出并防止幻觉。 */
data class VoiceCategoryOption(
    val id: Long,
    val name: String
)

/** 本地已经确定的字段；LLM 只负责补全剩余字段。 */
data class VoiceDraftHints(
    val type: TxType? = null,
    val amountCents: Long? = null,
    val categoryId: Long? = null,
    val date: LocalDate? = null
)

/** 本地快速解析结果，highConfidence=true 时可直接跳过 LLM。 */
data class VoiceFastResult(
    val draft: VoiceDraft,
    val hints: VoiceDraftHints,
    val highConfidence: Boolean
)
