package com.zhanglv.expense.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class VoiceConfig(
    val sttBaseUrl: String = DEFAULT_BASE_URL,
    val sttApiKey: String = "",
    val sttModel: String = DEFAULT_STT_MODEL,
    val llmSameAsStt: Boolean = true,
    val llmBaseUrl: String = DEFAULT_BASE_URL,
    val llmApiKey: String = "",
    val llmModel: String = DEFAULT_LLM_MODEL,
    val sttYuanPerSecond: String = "",
    val llmInputYuanPerMillion: String = "",
    val llmOutputYuanPerMillion: String = ""
) {
    val effectiveLlmBaseUrl: String
        get() = (if (llmSameAsStt) sttBaseUrl else llmBaseUrl).trim().trimEnd('/')

    val effectiveLlmApiKey: String
        get() = (if (llmSameAsStt) sttApiKey else llmApiKey).trim()

    val normalizedSttBaseUrl: String
        get() = sttBaseUrl.trim().trimEnd('/')

    val normalizedSttApiKey: String
        get() = sttApiKey.trim()

    val isSttConfigured: Boolean
        get() = normalizedSttBaseUrl.isNotEmpty() && normalizedSttApiKey.isNotEmpty() && sttModel.isNotBlank()

    val isLlmConfigured: Boolean
        get() = effectiveLlmBaseUrl.isNotEmpty() && effectiveLlmApiKey.isNotEmpty() && llmModel.isNotBlank()

    companion object {
        const val DEFAULT_BASE_URL = "https://api.siliconflow.cn/v1"
        const val DEFAULT_STT_MODEL = "Qwen/Qwen3-ASR-1.7B"
        const val DEFAULT_LLM_MODEL = "Qwen/Qwen3.6-35B-A3B"

        val STT_PRESETS = listOf(
            "Qwen/Qwen3-ASR-1.7B",
            "XingChenAGI/XingChenASR-V3.2-Ultra"
        )

        val LLM_PRESETS = listOf(
            "Qwen/Qwen3.6-35B-A3B",
            "Qwen/Qwen3-30B-A3B-Instruct-2507",
            "Qwen/Qwen3.5-9B"
        )
    }
}

/**
 * 语音记账配置持久化（独立 SharedPreferences，绝不导出到账本备份文件）。
 */
class VoiceSettings(context: Context) {
    val usageHistory = VoiceUsageHistory(context)

    private val preferences =
        context.applicationContext.getSharedPreferences("zhanglv_voice_settings", Context.MODE_PRIVATE)

    private val _config = MutableStateFlow(load())
    val config = _config.asStateFlow()

    fun update(newConfig: VoiceConfig) {
        val cleaned = newConfig.copy(
            sttBaseUrl = newConfig.sttBaseUrl.trim(),
            sttApiKey = newConfig.sttApiKey.trim(),
            sttModel = newConfig.sttModel.trim(),
            llmBaseUrl = newConfig.llmBaseUrl.trim(),
            llmApiKey = newConfig.llmApiKey.trim(),
            llmModel = newConfig.llmModel.trim(),
            sttYuanPerSecond = newConfig.sttYuanPerSecond.trim(),
            llmInputYuanPerMillion = newConfig.llmInputYuanPerMillion.trim(),
            llmOutputYuanPerMillion = newConfig.llmOutputYuanPerMillion.trim()
        )
        preferences.edit()
            .putString(KEY_STT_BASE_URL, cleaned.sttBaseUrl)
            .putString(KEY_STT_API_KEY, cleaned.sttApiKey)
            .putString(KEY_STT_MODEL, cleaned.sttModel)
            .putBoolean(KEY_LLM_SAME_AS_STT, cleaned.llmSameAsStt)
            .putString(KEY_LLM_BASE_URL, cleaned.llmBaseUrl)
            .putString(KEY_LLM_API_KEY, cleaned.llmApiKey)
            .putString(KEY_LLM_MODEL, cleaned.llmModel)
            .putString(KEY_STT_RATE, cleaned.sttYuanPerSecond)
            .putString(KEY_LLM_INPUT_RATE, cleaned.llmInputYuanPerMillion)
            .putString(KEY_LLM_OUTPUT_RATE, cleaned.llmOutputYuanPerMillion)
            .apply()
        _config.value = cleaned
    }

    fun clearApiKeys() {
        update(_config.value.copy(sttApiKey = "", llmApiKey = ""))
    }

    fun resetSiliconFlowDefaults() {
        val current = _config.value
        update(
            current.copy(
                sttBaseUrl = VoiceConfig.DEFAULT_BASE_URL,
                sttModel = VoiceConfig.DEFAULT_STT_MODEL,
                llmSameAsStt = true,
                llmBaseUrl = VoiceConfig.DEFAULT_BASE_URL,
                llmModel = VoiceConfig.DEFAULT_LLM_MODEL,
                sttYuanPerSecond = "",
                llmInputYuanPerMillion = "",
                llmOutputYuanPerMillion = ""
            )
        )
    }

    private fun load(): VoiceConfig = VoiceConfig(
        sttBaseUrl = preferences.getString(KEY_STT_BASE_URL, null)
            ?.takeIf { it.isNotBlank() } ?: VoiceConfig.DEFAULT_BASE_URL,
        sttApiKey = preferences.getString(KEY_STT_API_KEY, "") ?: "",
        sttModel = preferences.getString(KEY_STT_MODEL, null)
            ?.takeIf { it.isNotBlank() } ?: VoiceConfig.DEFAULT_STT_MODEL,
        llmSameAsStt = preferences.getBoolean(KEY_LLM_SAME_AS_STT, true),
        llmBaseUrl = preferences.getString(KEY_LLM_BASE_URL, null)
            ?.takeIf { it.isNotBlank() } ?: VoiceConfig.DEFAULT_BASE_URL,
        llmApiKey = preferences.getString(KEY_LLM_API_KEY, "") ?: "",
        llmModel = preferences.getString(KEY_LLM_MODEL, null)
            ?.takeIf { it.isNotBlank() } ?: VoiceConfig.DEFAULT_LLM_MODEL,
        sttYuanPerSecond = preferences.getString(KEY_STT_RATE, "").orEmpty(),
        llmInputYuanPerMillion = preferences.getString(KEY_LLM_INPUT_RATE, "").orEmpty(),
        llmOutputYuanPerMillion = preferences.getString(KEY_LLM_OUTPUT_RATE, "").orEmpty()
    )

    private companion object {
        const val KEY_STT_BASE_URL = "stt_base_url"
        const val KEY_STT_API_KEY = "stt_api_key"
        const val KEY_STT_MODEL = "stt_model"
        const val KEY_LLM_SAME_AS_STT = "llm_same_as_stt"
        const val KEY_LLM_BASE_URL = "llm_base_url"
        const val KEY_LLM_API_KEY = "llm_api_key"
        const val KEY_LLM_MODEL = "llm_model"
        const val KEY_STT_RATE = "stt_yuan_per_second"
        const val KEY_LLM_INPUT_RATE = "llm_input_yuan_per_million"
        const val KEY_LLM_OUTPUT_RATE = "llm_output_yuan_per_million"
    }
}
