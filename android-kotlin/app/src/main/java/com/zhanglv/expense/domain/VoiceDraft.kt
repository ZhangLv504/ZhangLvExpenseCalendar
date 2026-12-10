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

/** 同一段录音或文字产生的草稿，按原文中的账目顺序排列。 */
data class VoiceDraftBatch(val rawText: String, val drafts: List<VoiceDraft>)

/** 传给 LLM 的分类白名单条目：用 ID 代替中文分类名，缩短输出并防止幻觉。 */
data class VoiceCategoryOption(
    val id: Long,
    val name: String
)

/** 本地快速解析结果，highConfidence=true 时可直接跳过 LLM。 */
data class VoiceFastResult(
    val draft: VoiceDraft,
    val explicitDate: LocalDate?,
    val highConfidence: Boolean
)
