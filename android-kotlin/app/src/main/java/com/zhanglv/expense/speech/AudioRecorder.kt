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
        val instance = createRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(16000)
            setAudioChannels(1)
            setAudioEncodingBitRate(32000)
            // UI 计时器在 30s 正常收尾；MediaRecorder 多留 2s 兜底，避免部分 ROM 到点 stop 抛异常。
            setMaxDuration(MAX_DURATION_MS + 2_000)
            setOutputFile(file.absolutePath)
            prepare()
            start()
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
