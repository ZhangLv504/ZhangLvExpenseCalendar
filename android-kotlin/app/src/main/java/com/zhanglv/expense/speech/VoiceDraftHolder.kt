package com.zhanglv.expense.speech

import com.zhanglv.expense.domain.VoiceDraftBatch

/** 内存态一次性语音草稿传递容器（不写库、不进路由参数）。 */
class VoiceDraftHolder {
    private var pending: VoiceDraftBatch? = null

    @Synchronized
    fun submit(batch: VoiceDraftBatch) {
        pending = batch
    }

    @Synchronized
    fun take(): VoiceDraftBatch? = pending.also { pending = null }
}
