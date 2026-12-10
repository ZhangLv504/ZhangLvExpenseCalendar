package com.zhanglv.expense.ui.voice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zhanglv.expense.data.VoiceUsageHistory
import com.zhanglv.expense.domain.VoiceParsing
import com.zhanglv.expense.domain.VoiceServiceKind
import com.zhanglv.expense.domain.VoiceUsage
import com.zhanglv.expense.domain.VoiceTokens
import com.zhanglv.expense.ui.theme.LedgerPanel
import com.zhanglv.expense.ui.theme.LedgerTopBar
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DateFormat
import java.util.Date

@Composable
internal fun VoiceUsageScreen(history: VoiceUsageHistory, onBack: () -> Unit) {
    val entries by history.entries.collectAsStateWithLifecycle()
    Scaffold(topBar = { LedgerTopBar(title = "语音用量", onBack = onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    if (entries.isEmpty()) "暂无识别记录" else "最近 100 次识别，实际扣费以平台账单为准",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            items(entries, key = { it.id }) { entry ->
                LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            DateFormat.getDateTimeInstance().format(Date(entry.startedAtMs)),
                            style = MaterialTheme.typography.titleSmall
                        )
                        VoiceUsageDetails(entry)
                    }
                }
            }
        }
    }
}

@Composable
internal fun VoiceUsageDetails(usage: VoiceUsage) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (kind in VoiceServiceKind.entries) {
            val transcription = kind == VoiceServiceKind.TRANSCRIPTION
            val calls = usage.calls.filter { it.kind == kind }
            val title = if (transcription) "语音转写" else "账单解析"
            val local = usage.localTranscription.takeIf { transcription }
            val route = when {
                local != null -> "本地转写"
                transcription && calls.isNotEmpty() -> "云端转写"
                transcription -> "文字输入"
                usage.parsing == VoiceParsing.LOCAL -> "本地解析"
                usage.parsing == VoiceParsing.MODEL -> "大模型解析"
                else -> "等待解析"
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("$title · $route", style = MaterialTheme.typography.labelLarge)
                if (local != null) {
                    val seconds = BigDecimal.valueOf(local.durationMs, 3).stripTrailingZeros().toPlainString()
                    Text("${local.model} · ${seconds} 秒", style = MaterialTheme.typography.bodySmall)
                    Text("0 云端 token · ¥0.00", style = MaterialTheme.typography.bodySmall)
                } else if (calls.isEmpty()) {
                    val summary = when {
                        transcription || usage.parsing == VoiceParsing.LOCAL -> "0 token · ¥0.00"
                        usage.parsing == VoiceParsing.MODEL -> "等待接口返回用量"
                        else -> "尚未生成用量"
                    }
                    Text(summary, style = MaterialTheme.typography.bodySmall)
                } else {
                    Text(
                        calls.map { it.model }.distinct().joinToString(" / ") + " · ${calls.size} 次请求",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (transcription) {
                        val seconds = BigDecimal.valueOf(calls.sumOf { it.durationMs ?: 0L }, 3)
                            .stripTrailingZeros().toPlainString()
                        Text("音频时长 $seconds 秒", style = MaterialTheme.typography.bodySmall)
                    }
                    val tokens = calls.map { it.tokens }
                    Text(tokenSummary(tokens), style = MaterialTheme.typography.bodySmall)
                    val estimates = calls.mapNotNull { it.estimatedYuan }
                    val fee = if (estimates.isEmpty()) {
                        "预估费用待定"
                    } else {
                        val titlePrefix = if (estimates.size == calls.size) "预估费用" else "已知部分预估"
                        "$titlePrefix ¥${formatYuan(estimates.fold(BigDecimal.ZERO, BigDecimal::add))}"
                    }
                    Text(fee, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private fun tokenSummary(tokens: List<VoiceTokens>): String {
    fun count(values: List<Long?>): String? {
        val known = values.filterNotNull()
        if (known.isEmpty()) return null
        val total = known.fold(java.math.BigInteger.ZERO) { sum, value -> sum + java.math.BigInteger.valueOf(value) }
        return if (known.size == values.size) total.toString() else "$total（已知）"
    }
    val input = count(tokens.map { it.input })
    val output = count(tokens.map { it.output })
    val total = count(tokens.map { it.total })
    val fields = listOfNotNull(input?.let { "输入 $it" }, output?.let { "输出 $it" }, total?.let { "合计 $it" })
    return if (fields.isEmpty()) "Token 用量未返回" else fields.joinToString(" · ", postfix = " token")
}

private fun formatYuan(value: BigDecimal): String {
    if (value.signum() == 0) return "0.00"
    if (value < BigDecimal("0.00000001")) return "<0.00000001"
    return value.setScale(8, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
}
