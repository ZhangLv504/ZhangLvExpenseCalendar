package com.zhanglv.expense.speech

import com.zhanglv.expense.domain.VoiceDraft

/** 内存态一次性语音草稿传递容器（不写库、不进路由参数）。 */
class VoiceDraftHolder {
    private var pending: VoiceDraft? = null

    @Synchronized
    fun submit(draft: VoiceDraft) {
        pending = draft
    }

    @Synchronized
    fun take(): VoiceDraft? = pending.also { pending = null }
}
