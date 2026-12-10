package com.zhanglv.expense.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class VoiceConfig(
    val llmBaseUrl: String = DEFAULT_BASE_URL,
    val llmApiKey: String = "",
    val llmModel: String = DEFAULT_LLM_MODEL,
    val llmInputYuanPerMillion: String = "",
    val llmOutputYuanPerMillion: String = ""
) {
    val normalizedLlmBaseUrl: String
        get() = llmBaseUrl.trim().trimEnd('/')

    val normalizedLlmApiKey: String
        get() = llmApiKey.trim()

    val isLlmConfigured: Boolean
        get() = normalizedLlmBaseUrl.isNotEmpty() && normalizedLlmApiKey.isNotEmpty() && llmModel.isNotBlank()

    companion object {
        const val DEFAULT_BASE_URL = "https://api.siliconflow.cn/v1"
        const val DEFAULT_LLM_MODEL = "Qwen/Qwen3.6-35B-A3B"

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
            llmBaseUrl = newConfig.llmBaseUrl.trim(),
            llmApiKey = newConfig.llmApiKey.trim(),
            llmModel = newConfig.llmModel.trim(),
            llmInputYuanPerMillion = newConfig.llmInputYuanPerMillion.trim(),
            llmOutputYuanPerMillion = newConfig.llmOutputYuanPerMillion.trim()
        )
        preferences.edit()
            .remove(KEY_STT_BASE_URL)
            .remove(KEY_STT_API_KEY)
            .remove("stt_model")
            .remove("stt_yuan_per_second")
            .putBoolean(KEY_LLM_SAME_AS_STT, false)
            .putString(KEY_LLM_BASE_URL, cleaned.llmBaseUrl)
            .putString(KEY_LLM_API_KEY, cleaned.llmApiKey)
            .putString(KEY_LLM_MODEL, cleaned.llmModel)
            .putString(KEY_LLM_INPUT_RATE, cleaned.llmInputYuanPerMillion)
            .putString(KEY_LLM_OUTPUT_RATE, cleaned.llmOutputYuanPerMillion)
            .apply()
        _config.value = cleaned
    }

    fun clearApiKeys() {
        update(_config.value.copy(llmApiKey = ""))
    }

    fun resetSiliconFlowDefaults() {
        val current = _config.value
        update(
            current.copy(
                llmBaseUrl = VoiceConfig.DEFAULT_BASE_URL,
                llmModel = VoiceConfig.DEFAULT_LLM_MODEL,
                llmInputYuanPerMillion = "",
                llmOutputYuanPerMillion = ""
            )
        )
    }

    private fun load(): VoiceConfig {
        // 1.16.0 默认让 LLM 复用云端转写的账号。读取升级前实际生效的地址和 Key。
        val usedSharedEndpoint = preferences.getBoolean(KEY_LLM_SAME_AS_STT, true)
        val baseKey = if (usedSharedEndpoint) KEY_STT_BASE_URL else KEY_LLM_BASE_URL
        val secretKey = if (usedSharedEndpoint) KEY_STT_API_KEY else KEY_LLM_API_KEY
        return VoiceConfig(
            llmBaseUrl = preferences.getString(baseKey, null)
                ?.takeIf { it.isNotBlank() } ?: VoiceConfig.DEFAULT_BASE_URL,
            llmApiKey = preferences.getString(secretKey, "").orEmpty(),
            llmModel = preferences.getString(KEY_LLM_MODEL, null)
                ?.takeIf { it.isNotBlank() } ?: VoiceConfig.DEFAULT_LLM_MODEL,
            llmInputYuanPerMillion = preferences.getString(KEY_LLM_INPUT_RATE, "").orEmpty(),
            llmOutputYuanPerMillion = preferences.getString(KEY_LLM_OUTPUT_RATE, "").orEmpty()
        )
    }

    private companion object {
        const val KEY_STT_BASE_URL = "stt_base_url"
        const val KEY_STT_API_KEY = "stt_api_key"
        const val KEY_LLM_SAME_AS_STT = "llm_same_as_stt"
        const val KEY_LLM_BASE_URL = "llm_base_url"
        const val KEY_LLM_API_KEY = "llm_api_key"
        const val KEY_LLM_MODEL = "llm_model"
        const val KEY_LLM_INPUT_RATE = "llm_input_yuan_per_million"
        const val KEY_LLM_OUTPUT_RATE = "llm_output_yuan_per_million"
    }
}
