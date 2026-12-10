package com.zhanglv.expense.speech

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import java.io.File

/**
 * 原生短语音录音器：16kHz 单声道 AAC (.m4a)，临时存储于 cacheDir，识别后立即删除。
 */
class AudioRecorder(context: Context) {

    private val appContext = context.applicationContext
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L

    fun start(): File {
        cancelAndDelete()
        val file = File(appContext.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
        val instance = createRecorder()
        try {
            instance.setAudioSource(MediaRecorder.AudioSource.MIC)
            instance.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            instance.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            instance.setAudioSamplingRate(16000)
            instance.setAudioChannels(1)
            instance.setAudioEncodingBitRate(32000)
            // UI 计时器在 30s 收尾，MediaRecorder 另留 2s 兜底。
            instance.setMaxDuration(MAX_DURATION_MS + 2_000)
            instance.setOutputFile(file.absolutePath)
            instance.prepare()
            instance.start()
        } catch (e: Exception) {
            runCatching { instance.release() }
            file.delete()
            throw e
        }
        recorder = instance
        outputFile = file
        startedAtMs = SystemClock.elapsedRealtime()
        return file
    }

    fun maxAmplitude(): Int = runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)

    fun stopAndGetFile(): Pair<File, Long> {
        val current = recorder ?: throw IllegalStateException("未处于录音状态")
        val file = outputFile ?: throw IllegalStateException("录音文件不存在")
        val durationMs = (SystemClock.elapsedRealtime() - startedAtMs).coerceAtLeast(0L)
        recorder = null
        outputFile = null
        try {
            current.stop()
        } catch (e: RuntimeException) {
            file.delete()
            throw IllegalStateException("录音失败，请重试", e)
        } finally {
            runCatching { current.release() }
        }
        return file to durationMs
    }

    fun cancelAndDelete() {
        val current = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        if (current != null) {
            runCatching { current.stop() }
            runCatching { current.release() }
        }
        file?.delete()
    }

    @Suppress("DEPRECATION")
    private fun createRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(appContext)
        } else {
            MediaRecorder()
        }

    companion object {
        const val MAX_DURATION_MS = 30_000
        const val MIN_DURATION_MS = 600L
    }
}
