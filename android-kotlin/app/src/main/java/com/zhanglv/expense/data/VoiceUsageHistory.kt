package com.zhanglv.expense.data

import android.content.Context
import com.zhanglv.expense.domain.LocalTranscription
import com.zhanglv.expense.domain.VoiceApiUsage
import com.zhanglv.expense.domain.VoiceParsing
import com.zhanglv.expense.domain.VoiceServiceKind
import com.zhanglv.expense.domain.VoiceTokens
import com.zhanglv.expense.domain.VoiceUsage
import com.zhanglv.expense.domain.VoiceUsageRecorder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/** 设备本地的语音用量明细，保留最近 100 次。 */
class VoiceUsageHistory(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences("zhanglv_voice_usage", Context.MODE_PRIVATE)
    private val _entries = MutableStateFlow(VoiceUsageJson.decode(preferences.getString(KEY, null)))
    val entries = _entries.asStateFlow()

    fun start(): VoiceUsageRecorder = VoiceUsageRecorder(::record)

    @Synchronized
    private fun record(usage: VoiceUsage) {
        val updated = (listOf(usage) + _entries.value.filterNot { it.id == usage.id }).take(100)
        preferences.edit().putString(KEY, VoiceUsageJson.encode(updated)).apply()
        _entries.value = updated
    }

    private companion object { const val KEY = "entries" }
}

internal object VoiceUsageJson {
    fun encode(entries: List<VoiceUsage>): String = JSONArray().apply {
        entries.forEach { usage ->
            put(JSONObject()
                .put("id", usage.id)
                .put("time", usage.startedAtMs)
                .put("parsing", usage.parsing?.name)
                .put("localTranscription", usage.localTranscription?.let {
                    JSONObject().put("model", it.model).put("duration", it.durationMs)
                })
                .put("calls", JSONArray().apply {
                    usage.calls.forEach { call ->
                        put(JSONObject()
                            .put("kind", call.kind.name)
                            .put("model", call.model)
                            .put("status", call.httpStatus)
                            .put("duration", call.durationMs)
                            .put("input", call.tokens.input)
                            .put("output", call.tokens.output)
                            .put("total", call.tokens.total)
                            .put("yuan", call.estimatedYuan?.toPlainString()))
                    }
                }))
        }
    }.toString()

    fun decode(raw: String?): List<VoiceUsage> {
        val rows = runCatching { JSONArray(raw ?: "[]") }.getOrNull() ?: return emptyList()
        return (0 until rows.length()).mapNotNull { index ->
            runCatching { decodeEntry(rows.getJSONObject(index)) }.getOrNull()
        }
    }

    private fun decodeEntry(row: JSONObject): VoiceUsage {
        val calls = row.getJSONArray("calls")
        return VoiceUsage(
            id = row.getString("id"),
            startedAtMs = row.getLong("time"),
            parsing = row.opt("parsing")?.toString()?.let(VoiceParsing::valueOf),
            localTranscription = row.optJSONObject("localTranscription")?.let {
                LocalTranscription(it.getString("model"), it.getLong("duration"))
            },
            calls = List(calls.length()) { index ->
                val call = calls.getJSONObject(index)
                VoiceApiUsage(
                    kind = VoiceServiceKind.valueOf(call.getString("kind")),
                    model = call.getString("model"),
                    httpStatus = call.opt("status")?.toString()?.toIntOrNull(),
                    durationMs = call.longOrNull("duration"),
                    tokens = VoiceTokens(call.longOrNull("input"), call.longOrNull("output"), call.longOrNull("total")),
                    estimatedYuan = call.opt("yuan")?.toString()?.toBigDecimalOrNull()
                )
            }
        )
    }

    private fun JSONObject.longOrNull(key: String): Long? = opt(key)?.toString()?.toLongOrNull()
}
