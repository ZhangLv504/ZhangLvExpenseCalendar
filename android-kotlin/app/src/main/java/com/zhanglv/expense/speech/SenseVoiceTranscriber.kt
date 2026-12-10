package com.zhanglv.expense.speech

import android.content.res.AssetManager
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.SystemClock
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineSenseVoiceModelConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteOrder

internal class SenseVoiceTranscriber(private val assets: AssetManager) {
    private val recognitionLock = Mutex()

    suspend fun transcribe(file: File): String = withContext(Dispatchers.IO) {
        // Native 推理不能中途取消，先完成释放，再允许下一轮加载模型。
        recognitionLock.withLock {
            val audio = readPcm(file)
            ensureActive()
            try {
                recognize(audio)
            } catch (e: LinkageError) {
                throw IllegalStateException("本机无法加载离线语音引擎，可改用文字输入", e)
            }
        }
    }

    private fun recognize(audio: PcmAudio): String {
        val recognizer = OfflineRecognizer(
            assetManager = assets,
            config = OfflineRecognizerConfig(
                modelConfig = OfflineModelConfig(
                    senseVoice = OfflineSenseVoiceModelConfig(
                        model = "sensevoice/model.int8.onnx",
                        language = "zh",
                        useInverseTextNormalization = true
                    ),
                    tokens = "sensevoice/tokens.txt",
                    numThreads = 2
                )
            )
        )
        try {
            val stream = recognizer.createStream()
            try {
                stream.acceptWaveform(audio.samples, audio.sampleRate)
                recognizer.decode(stream)
                return recognizer.getResult(stream).text
            } finally {
                stream.release()
            }
        } finally {
            recognizer.release()
        }
    }

    private suspend fun readPcm(file: File): PcmAudio {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(file.absolutePath)
            val track = (0 until extractor.trackCount).firstOrNull {
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            } ?: error("录音文件没有音轨，请重新录音")
            val format = extractor.getTrackFormat(track)
            extractor.selectTrack(track)
            val codec = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME)!!)
            try {
                format.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
                codec.configure(format, null, null, 0)
                codec.start()
                return decodePcm(extractor, codec)
            } finally {
                codec.release()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException("无法读取录音，请重新录音", e)
        } finally {
            extractor.release()
        }
    }

    private suspend fun decodePcm(extractor: MediaExtractor, codec: MediaCodec): PcmAudio {
        val info = MediaCodec.BufferInfo()
        val deadline = SystemClock.elapsedRealtime() + 10_000
        var inputEnded = false
        var sampleRate = 0
        var channels = 0
        var pcm = FloatArray(0)
        var frames = 0
        while (SystemClock.elapsedRealtime() < deadline) {
            currentCoroutineContext().ensureActive()
            if (!inputEnded) {
                val inputIndex = codec.dequeueInputBuffer(10_000)
                if (inputIndex >= 0) {
                    val buffer = checkNotNull(codec.getInputBuffer(inputIndex))
                    val size = extractor.readSampleData(buffer, 0)
                    inputEnded = size < 0
                    if (inputEnded) {
                        codec.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    } else {
                        codec.queueInputBuffer(inputIndex, 0, size, extractor.sampleTime, 0)
                        extractor.advance()
                    }
                }
            }
            val outputIndex = codec.dequeueOutputBuffer(info, 10_000)
            if (outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                val format = codec.outputFormat
                val rate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                val channelCount = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                val encoding = if (format.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                    format.getInteger(MediaFormat.KEY_PCM_ENCODING)
                } else {
                    AudioFormat.ENCODING_PCM_16BIT
                }
                check(rate in 8_000..96_000 && channelCount in 1..2 && encoding == AudioFormat.ENCODING_PCM_16BIT)
                check(frames == 0 || (rate == sampleRate && channelCount == channels))
                sampleRate = rate
                channels = channelCount
                if (frames == 0) pcm = FloatArray(sampleRate * (AudioRecorder.MAX_DURATION_MS / 1_000 + 3))
            }
            if (outputIndex >= 0) {
                if (info.size > 0) {
                    check(channels > 0 && info.size % (2 * channels) == 0)
                    val buffer = checkNotNull(codec.getOutputBuffer(outputIndex))
                    buffer.position(info.offset)
                    buffer.limit(info.offset + info.size)
                    val samples = buffer.order(ByteOrder.nativeOrder()).asShortBuffer()
                    val frameCount = samples.remaining() / channels
                    check(frameCount <= pcm.size - frames)
                    repeat(frameCount) {
                        var sum = samples.get().toInt()
                        if (channels == 2) sum += samples.get().toInt()
                        pcm[frames++] = sum / (channels * 32768f)
                    }
                }
                codec.releaseOutputBuffer(outputIndex, false)
                if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                    check(frames > 0)
                    return PcmAudio(pcm.copyOf(frames), sampleRate)
                }
            }
        }
        error("录音解码超时")
    }

    private data class PcmAudio(val samples: FloatArray, val sampleRate: Int)
}
