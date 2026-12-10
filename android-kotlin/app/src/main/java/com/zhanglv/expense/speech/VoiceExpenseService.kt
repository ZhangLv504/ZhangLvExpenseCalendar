package com.zhanglv.expense.speech

import com.zhanglv.expense.data.VoiceConfig
import com.zhanglv.expense.domain.CategoryRecord
import com.zhanglv.expense.domain.LocalTranscription
import com.zhanglv.expense.domain.LlmRetryPolicy
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.domain.VoiceApiUsage
import com.zhanglv.expense.domain.VoiceCategoryOption
import com.zhanglv.expense.domain.VoiceDraftBatch
import com.zhanglv.expense.domain.VoiceFastParser
import com.zhanglv.expense.domain.VoiceJsonDecoder
import com.zhanglv.expense.domain.VoiceParsing
import com.zhanglv.expense.domain.VoicePricing
import com.zhanglv.expense.domain.VoiceServiceKind
import com.zhanglv.expense.domain.VoiceTokens
import com.zhanglv.expense.domain.VoiceUsageRecorder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.time.LocalDate

/**
 * 设备内转写和本地规则负责普通账目，复杂文本通过用户配置的接口解析。
 */
class VoiceExpenseService(private val transcribe: suspend (File) -> String) {

    private data class LlmHttpResult(
        val code: Int,
        val body: String,
        val retryAfterSeconds: Long? = null,
        val attempts: Int = 1
    )

    private class LlmTransportException(
        message: String,
        cause: Throwable
    ) : IllegalStateException(message, cause)

    suspend fun transcribeAndParse(
        audioFile: File,
        durationMs: Long,
        config: VoiceConfig,
        categories: List<CategoryRecord>,
        usage: VoiceUsageRecorder,
        today: LocalDate = LocalDate.now(),
        onStage: (String) -> Unit,
        onRawText: (String) -> Unit = {}
    ): VoiceDraftBatch {
        onStage("正在本地转写语音…")
        val rawText = try {
            transcribe(audioFile).trim()
        } finally {
            audioFile.delete()
        }
        check(rawText.isNotEmpty()) { "未识别到有效语音，请靠近麦克风重试" }
        usage.recordLocalTranscription(LocalTranscription(LOCAL_MODEL, durationMs))
        onRawText(rawText)
        return parseText(rawText, config, categories, usage, today, onStage)
    }

    suspend fun parseText(
        rawText: String,
        config: VoiceConfig,
        categories: List<CategoryRecord>,
        usage: VoiceUsageRecorder,
        today: LocalDate = LocalDate.now(),
        onStage: (String) -> Unit
    ): VoiceDraftBatch = withContext(Dispatchers.IO) {
        val cleanText = rawText.trim()
        if (cleanText.isEmpty()) {
            throw IllegalStateException("请输入或说出账目内容")
        }

        onStage("正在尝试本地解析…")
        val categoryOptions = toCategoryOptions(categories)
        val localEntries = VoiceFastParser.parseIndependentEntries(cleanText, today, categoryOptions)
        if (localEntries != null && (
                localEntries.all { it.highConfidence } || (!config.isLlmConfigured && localEntries.size == 1)
            )
        ) {
            usage.markParsing(VoiceParsing.LOCAL)
            onStage("本地解析完成")
            return@withContext VoiceDraftBatch(cleanText, localEntries.map { it.draft })
        }
        if (!config.isLlmConfigured) {
            throw IllegalStateException("这段账目需要智能解析。请配置大模型接口，或将账目分行并补全金额")
        }

        usage.markParsing(VoiceParsing.MODEL)
        onStage("正在调用大模型…")
        val systemPrompt = VoiceJsonDecoder.buildCompactSystemPrompt(today, categoryOptions)
        val endpoint = "${config.normalizedLlmBaseUrl}/chat/completions"
        val apiKey = config.normalizedLlmApiKey
        val recordAttempt: (LlmHttpResult?) -> Unit = { response ->
            val root = response?.let { runCatching { JSONObject(it.body) }.getOrNull() }
            val model = root?.optString("model")?.takeIf { it.isNotBlank() } ?: config.llmModel
            val tokens = VoiceTokens.fromResponse(root)
            val matchesConfig = model == config.llmModel
            val estimate = VoicePricing.model(
                config.normalizedLlmBaseUrl, model, tokens,
                config.llmInputYuanPerMillion.takeIf { matchesConfig }.orEmpty(),
                config.llmOutputYuanPerMillion.takeIf { matchesConfig }.orEmpty()
            )
            usage.record(VoiceApiUsage(VoiceServiceKind.MODEL, model, response?.code, tokens = tokens, estimatedYuan = estimate))
        }

        // Qwen3 系列关闭慢思考可显著省 token；其他兼容平台不带扩展字段，避免 400 后的重复请求。
        val includeThinkingControl = config.llmModel.contains("Qwen3", ignoreCase = true)
        val primaryBody = buildChatRequestBody(
            model = config.llmModel,
            systemPrompt = systemPrompt,
            userText = cleanText,
            includeThinkingControl = includeThinkingControl
        )
        var result = postChatWithRetry(endpoint, apiKey, primaryBody, recordAttempt)
        if (result.code == 400 && includeThinkingControl) {
            val fallbackBody = buildChatRequestBody(
                model = config.llmModel,
                systemPrompt = systemPrompt,
                userText = cleanText,
                includeThinkingControl = false
            )
            result = postChatWithRetry(endpoint, apiKey, fallbackBody, recordAttempt)
        }

        val (code, body, _, attempts) = result
        if (code !in 200..299) {
            val retried = if (attempts > 1) "（已自动重试 ${attempts - 1} 次）" else ""
            throw IllegalStateException(retried + formatHttpError(code, body))
        }

        val content = extractAssistantContent(body)
        VoiceJsonDecoder.decodeBatch(cleanText, content, today, categoryOptions)
    }

    suspend fun testConnection(config: VoiceConfig): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(config.isLlmConfigured) { "请先填写大模型接口地址、API Key 和模型" }
            checkModelsEndpoint(config.normalizedLlmBaseUrl, config.normalizedLlmApiKey)
            "大模型接口连接成功"
        }
    }

    private fun checkModelsEndpoint(baseUrl: String, apiKey: String) {
        val connection = (URL("$baseUrl/models").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = CONNECT_TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $apiKey")
        }
        try {
            val code = connection.responseCode
            val body = readResponseBody(connection, code)
            if (code !in 200..299) {
                throw IllegalStateException(formatHttpError(code, body))
            }
        } catch (e: SocketTimeoutException) {
            throw IllegalStateException("连接超时，请检查网络或接口地址", e)
        } catch (e: IOException) {
            throw IllegalStateException("网络请求失败：${e.message ?: "无法连接服务器"}", e)
        } finally {
            connection.disconnect()
        }
    }

    private fun toCategoryOptions(
        categories: List<CategoryRecord>
    ): Map<TxType, List<VoiceCategoryOption>> = mapOf(
        TxType.EXPENSE to categories.filter { it.type == TxType.EXPENSE }
            .map { VoiceCategoryOption(it.id, it.name) },
        TxType.INCOME to categories.filter { it.type == TxType.INCOME }
            .map { VoiceCategoryOption(it.id, it.name) }
    )

    private fun buildChatRequestBody(
        model: String,
        systemPrompt: String,
        userText: String,
        includeThinkingControl: Boolean
    ): String {
        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", systemPrompt))
            .put(JSONObject().put("role", "user").put("content", userText))

        return JSONObject().apply {
            put("model", model)
            put("temperature", 0.0)
            put("max_tokens", 1200)
            put("messages", messages)
            if (includeThinkingControl) {
                put("enable_thinking", false)
            }
        }.toString()
    }

    private suspend fun postChatWithRetry(
        endpoint: String,
        apiKey: String,
        payload: String,
        onAttempt: (LlmHttpResult?) -> Unit
    ): LlmHttpResult {
        var lastTransport: LlmTransportException? = null
        repeat(LlmRetryPolicy.MAX_ATTEMPTS) { attempt ->
            try {
                val result = postJson(endpoint, apiKey, payload)
                onAttempt(result)
                if (!LlmRetryPolicy.shouldRetryHttp(result.code, attempt)) {
                    return result.copy(attempts = attempt + 1)
                }
                delay(LlmRetryPolicy.delayMs(result.retryAfterSeconds, attempt))
            } catch (e: LlmTransportException) {
                onAttempt(null)
                if (!LlmRetryPolicy.shouldRetryTransport(e.cause) ||
                    attempt == LlmRetryPolicy.MAX_ATTEMPTS - 1
                ) {
                    throw e
                }
                lastTransport = e
                delay(LlmRetryPolicy.delayMs(null, attempt))
            }
        }
        throw lastTransport ?: IllegalStateException("智能解析失败，请稍后重试")
    }

    private fun postJson(endpoint: String, apiKey: String, payload: String): LlmHttpResult {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doInput = true
            doOutput = true
            useCaches = false
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        return try {
            connection.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val body = readResponseBody(connection, code)
            val retryAfterSeconds = LlmRetryPolicy.parseRetryAfter(
                connection.getHeaderField("Retry-After")
            )
            LlmHttpResult(code, body, retryAfterSeconds)
        } catch (e: SocketTimeoutException) {
            throw LlmTransportException("智能解析超时，请检查网络后重试", e)
        } catch (e: IOException) {
            throw LlmTransportException("网络连接失败，请检查网络后重试", e)
        } finally {
            connection.disconnect()
        }
    }

    private fun extractAssistantContent(body: String): String {
        val root = JSONObject(body)
        val choices = root.optJSONArray("choices") ?: return ""
        if (choices.length() == 0) return ""
        val choice = choices.getJSONObject(0)
        check(choice.optString("finish_reason") != "length") { "解析结果过长，请将账目分成几段重试" }
        val message = choice.optJSONObject("message") ?: return ""
        return message.optString("content", "")
    }

    private fun readResponseBody(connection: HttpURLConnection, code: Int): String {
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        return stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
    }

    private fun formatHttpError(code: Int, body: String): String {
        if (code == 401 || code == 403) {
            return "API Key 无效或无权限（HTTP $code），请检查语音设置"
        }
        if (code == 429) {
            return "请求过于频繁（HTTP 429），请稍后再试"
        }
        val detail = runCatching {
            val root = JSONObject(body)
            root.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
                ?: root.optString("message").takeIf { it.isNotBlank() }
        }.getOrNull()
        return if (detail != null) {
            "接口返回异常（HTTP $code）：$detail"
        } else {
            "接口返回异常（HTTP $code）"
        }
    }

    companion object {
        const val LOCAL_MODEL = "SenseVoiceSmall INT8"
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 25_000
    }
}
