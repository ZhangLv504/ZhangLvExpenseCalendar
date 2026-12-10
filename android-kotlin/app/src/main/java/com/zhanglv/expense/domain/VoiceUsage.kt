package com.zhanglv.expense.domain

import org.json.JSONObject
import java.math.BigDecimal
import java.util.UUID

enum class VoiceServiceKind { TRANSCRIPTION, MODEL }
enum class VoiceParsing { LOCAL, MODEL }

data class VoiceTokens(val input: Long?, val output: Long?, val total: Long?) {
    companion object {
        val UNKNOWN = VoiceTokens(null, null, null)

        fun fromResponse(root: JSONObject?): VoiceTokens {
            val usage = root?.optJSONObject("usage") ?: return UNKNOWN
            val input = usage.nonNegativeLong("prompt_tokens") ?: usage.nonNegativeLong("input_tokens")
            val output = usage.nonNegativeLong("completion_tokens") ?: usage.nonNegativeLong("output_tokens")
            val total = usage.nonNegativeLong("total_tokens")
                ?: if (input != null && output != null && input <= Long.MAX_VALUE - output) input + output else null
            return VoiceTokens(input, output, total)
        }

        private fun JSONObject.nonNegativeLong(name: String): Long? =
            opt(name)?.toString()?.toLongOrNull()?.takeIf { it >= 0 }
    }
}

data class VoiceApiUsage(
    val kind: VoiceServiceKind,
    val model: String,
    val httpStatus: Int?,
    val durationMs: Long? = null,
    val tokens: VoiceTokens = VoiceTokens.UNKNOWN,
    val estimatedYuan: BigDecimal? = null
)

data class VoiceUsage(
    val id: String,
    val startedAtMs: Long,
    val parsing: VoiceParsing? = null,
    val calls: List<VoiceApiUsage> = emptyList()
)

/** 按请求更新同一条识别记录，取消草稿或重试时也能保留已完成的云端用量。 */
class VoiceUsageRecorder(private val persist: (VoiceUsage) -> Unit) {
    private var current = VoiceUsage(UUID.randomUUID().toString(), System.currentTimeMillis())

    @Synchronized
    fun snapshot(): VoiceUsage = current

    @Synchronized
    fun record(call: VoiceApiUsage) {
        current = current.copy(calls = current.calls + call)
        persist(current)
    }

    @Synchronized
    fun markParsing(parsing: VoiceParsing) {
        current = current.copy(parsing = parsing)
        persist(current)
    }
}

/** 参考价仅在对应的平台与模型下使用，金额按人民币估算。 */
object VoicePricing {
    private const val SILICONFLOW = "https://api.siliconflow.cn/v1"
    private val RATE = Regex("""\d{1,9}(\.\d{1,9})?""")

    fun parseRate(text: String): BigDecimal? = text.trim().takeIf(RATE::matches)?.toBigDecimalOrNull()

    fun transcription(
        baseUrl: String,
        model: String,
        durationMs: Long,
        customRate: String
    ): BigDecimal? {
        val price = parseRate(customRate) ?: when {
            baseUrl == SILICONFLOW && model == "Qwen/Qwen3-ASR-1.7B" -> BigDecimal("0.00022")
            else -> return null
        }
        return price.multiply(BigDecimal.valueOf(durationMs)).movePointLeft(3)
    }

    fun model(
        baseUrl: String,
        model: String,
        tokens: VoiceTokens,
        customInput: String,
        customOutput: String
    ): BigDecimal? {
        val input = tokens.input ?: return null
        val output = tokens.output ?: return null
        val defaultRates = if (baseUrl == SILICONFLOW && model == "Qwen/Qwen3.6-35B-A3B") {
            BigDecimal("1.80") to BigDecimal("10.80")
        } else {
            null
        }
        val inputRate = parseRate(customInput) ?: defaultRates?.first ?: return null
        val outputRate = parseRate(customOutput) ?: defaultRates?.second ?: return null
        return inputRate.multiply(BigDecimal.valueOf(input))
            .add(outputRate.multiply(BigDecimal.valueOf(output)))
            .movePointLeft(6)
    }
}
