package com.zhanglv.expense.domain

import com.zhanglv.expense.data.VoiceUsageJson
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class VoiceUsageTest {
    private val siliconFlow = "https://api.siliconflow.cn/v1"

    @Test
    fun readsBothResponseFormatsAndKeepsUnreportedTokensUnknown() {
        assertEquals(VoiceTokens(180L, 23L, 203L), VoiceTokens.fromResponse(JSONObject(
            """{"usage":{"prompt_tokens":180,"completion_tokens":23,"total_tokens":203}}"""
        )))
        assertEquals(VoiceTokens(17L, 8L, 25L), VoiceTokens.fromResponse(JSONObject(
            """{"usage":{"input_tokens":17,"output_tokens":8}}"""
        )))
        assertEquals(VoiceTokens.UNKNOWN, VoiceTokens.fromResponse(JSONObject(
            """{"text":"午饭35元","usage":{"input_tokens":null,"output_tokens":-1}}"""
        )))
    }

    @Test
    fun usesSeparateDurationAndTokenPricesWithSubCentPrecision() {
        val audio = VoicePricing.transcription(siliconFlow, "Qwen/Qwen3-ASR-1.7B", 1500, "")
        val model = VoicePricing.model(siliconFlow, "Qwen/Qwen3.6-35B-A3B", VoiceTokens(200L, 100L, 300L), "", "")
        assertEquals(BigDecimal("0.00033"), audio?.stripTrailingZeros())
        assertEquals(BigDecimal("0.00144"), model?.stripTrailingZeros())
        assertNull(VoicePricing.transcription("https://other.invalid/v1", "Qwen/Qwen3-ASR-1.7B", 1500, ""))
        assertNull(VoicePricing.model(siliconFlow, "Qwen/Qwen3.6-35B-A3B", VoiceTokens(null, null, 300L), "", ""))
    }

    @Test
    fun usesCustomPricesAndPreservesFreeAsDistinctFromUnknown() {
        val audio = VoicePricing.transcription("https://other.invalid/v1", "asr", 2400, "0")
        val model = VoicePricing.model("https://other.invalid/v1", "llm", VoiceTokens(100L, 20L, 120L), "2", "6")
        assertEquals(BigDecimal.ZERO, audio?.stripTrailingZeros())
        assertEquals(BigDecimal("0.00032"), model?.stripTrailingZeros())
    }

    @Test
    fun persistsMultipleAttemptsUnderOneRecognitionAndDecodesTheHistory() {
        val history = mutableListOf<VoiceUsage>()
        val tracker = VoiceUsageRecorder(history::add)
        tracker.record(VoiceApiUsage(VoiceServiceKind.TRANSCRIPTION, "asr", 200, durationMs = 1200))
        tracker.markParsing(VoiceParsing.MODEL)
        tracker.record(VoiceApiUsage(VoiceServiceKind.MODEL, "llm", 503))
        tracker.record(VoiceApiUsage(
            VoiceServiceKind.MODEL, "llm", 200, tokens = VoiceTokens(12L, 7L, 19L),
            estimatedYuan = BigDecimal("0.000012")
        ))
        val summary = tracker.snapshot()
        assertEquals(1, history.map { it.id }.distinct().size)
        assertEquals(listOf(200, 503, 200), summary.calls.map { it.httpStatus })
        assertEquals(listOf(summary), VoiceUsageJson.decode(VoiceUsageJson.encode(listOf(summary))))
    }
}
