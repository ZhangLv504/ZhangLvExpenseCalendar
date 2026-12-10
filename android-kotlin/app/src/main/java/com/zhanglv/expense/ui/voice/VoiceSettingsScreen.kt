package com.zhanglv.expense.ui.voice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zhanglv.expense.data.VoiceConfig
import com.zhanglv.expense.data.VoiceSettings
import com.zhanglv.expense.domain.VoicePricing
import com.zhanglv.expense.speech.VoiceExpenseService
import com.zhanglv.expense.ui.home.ZzzInkMuted
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.zzzWallpaper
import com.zhanglv.expense.ui.theme.LedgerActionBar
import com.zhanglv.expense.ui.theme.LedgerButton
import com.zhanglv.expense.ui.theme.LedgerChip
import com.zhanglv.expense.ui.theme.LedgerOutlineButton
import com.zhanglv.expense.ui.theme.LedgerPanel
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.LedgerTopBar
import com.zhanglv.expense.ui.theme.isZzzTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceSettingsScreen(
    voiceSettings: VoiceSettings,
    voiceExpenseService: VoiceExpenseService,
    onOpenUsage: () -> Unit,
    onBack: () -> Unit
) {
    val saved by voiceSettings.config.collectAsStateWithLifecycle()
    val zzz = isZzzTheme
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var llmBaseUrl by remember(saved) { mutableStateOf(saved.llmBaseUrl) }
    var llmApiKey by remember(saved) { mutableStateOf(saved.llmApiKey) }
    var llmModel by remember(saved) { mutableStateOf(saved.llmModel) }
    val llmEndpoint = llmBaseUrl.trim().trimEnd('/')
    var llmInputRate by remember(saved, llmEndpoint, llmModel.trim()) {
        mutableStateOf(saved.llmInputYuanPerMillion.takeIf {
            llmEndpoint == saved.normalizedLlmBaseUrl && llmModel.trim() == saved.llmModel
        }.orEmpty())
    }
    var llmOutputRate by remember(saved, llmEndpoint, llmModel.trim()) {
        mutableStateOf(saved.llmOutputYuanPerMillion.takeIf {
            llmEndpoint == saved.normalizedLlmBaseUrl && llmModel.trim() == saved.llmModel
        }.orEmpty())
    }

    var showLlmKey by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }

    fun currentDraftConfig(): VoiceConfig = VoiceConfig(
        llmBaseUrl = llmBaseUrl,
        llmApiKey = llmApiKey,
        llmModel = llmModel,
        llmInputYuanPerMillion = llmInputRate,
        llmOutputYuanPerMillion = llmOutputRate
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LedgerTopBar(
                title = "语音设置",
                subtitle = "HDD // VOICE",
                onBack = onBack,
                actions = { TextButton(onClick = onOpenUsage) { Text("用量记录") } }
            )
        },
        bottomBar = {
            LedgerActionBar {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LedgerOutlineButton(
                        onClick = {
                            if (testing) return@LedgerOutlineButton
                            testing = true
                            val draft = currentDraftConfig()
                            scope.launch {
                                val res = voiceExpenseService.testConnection(draft)
                                testing = false
                                snackbarHostState.showSnackbar(
                                    res.getOrElse { it.message ?: "连接失败" }
                                )
                            }
                        },
                        enabled = !testing
                    ) {
                        Text(if (testing) "测试中…" else "测试连接")
                    }
                    LedgerButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (listOf(llmInputRate, llmOutputRate).any {
                                    it.isNotBlank() && VoicePricing.parseRate(it) == null
                                }
                            ) {
                                scope.launch { snackbarHostState.showSnackbar("单价须为非负数，最多九位小数") }
                                return@LedgerButton
                            }
                            voiceSettings.update(currentDraftConfig())
                            scope.launch { snackbarHostState.showSnackbar("语音设置已保存") }
                        }
                    ) {
                        Text("保存配置")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (zzz) Modifier.zzzWallpaper() else Modifier)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LedgerSectionLabel("本地语音转写")
                    Text(
                        text = "${VoiceExpenseService.LOCAL_MODEL} · 普通话 · 支持标点",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "转写在设备上完成，费用 ¥0.00。复杂账目可配置大模型处理转写文本。",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LedgerSectionLabel("大模型接口与密钥")
                    Text(
                        text = "默认预置硅基流动（SiliconFlow），也兼容任意 OpenAI 格式平台。",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LedgerTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = llmBaseUrl,
                        onValueChange = { llmBaseUrl = it },
                        label = "接口地址（Base URL）",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                    )
                    LedgerTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = llmApiKey,
                        onValueChange = { llmApiKey = it },
                        label = "API Key（如 sk-xxxx）",
                        singleLine = true,
                        visualTransformation = if (showLlmKey) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(onClick = { showLlmKey = !showLlmKey }) {
                                Text(if (showLlmKey) "隐藏" else "显示")
                            }
                        }
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LedgerOutlineButton(
                            onClick = {
                                llmBaseUrl = VoiceConfig.DEFAULT_BASE_URL
                                llmModel = VoiceConfig.DEFAULT_LLM_MODEL
                                voiceSettings.resetSiliconFlowDefaults()
                                scope.launch { snackbarHostState.showSnackbar("已恢复硅基流动推荐配置") }
                            }
                        ) { Text("恢复硅基流动默认") }
                        TextButton(
                            onClick = {
                                llmApiKey = ""
                                voiceSettings.clearApiKeys()
                                scope.launch { snackbarHostState.showSnackbar("已清空本地 API Key") }
                            }
                        ) { Text("清空密钥") }
                    }
                }
            }

            LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LedgerSectionLabel("模型配置")
                    LedgerTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = llmModel,
                        onValueChange = { llmModel = it },
                        label = "语义解析大模型（LLM）",
                        singleLine = true
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VoiceConfig.LLM_PRESETS.forEach { preset ->
                            LedgerChip(
                                selected = llmModel.trim() == preset,
                                onClick = { llmModel = preset },
                                label = { Text(preset.substringAfterLast('/')) }
                            )
                        }
                    }
                    Text(
                        text = "默认推荐 Qwen3.6-35B-A3B（已关闭慢思考，兼顾复杂满减/打折/AA 算术与快速响应）。",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LedgerPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("费用估算", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "默认硅基流动模型有内置参考价。可为当前接口和模型填写自定义人民币单价，留空使用可用参考价。",
                        style = MaterialTheme.typography.bodySmall
                    )
                    VoiceRateField(llmInputRate, { llmInputRate = it }, "模型输入（元/百万 token）")
                    VoiceRateField(llmOutputRate, { llmOutputRate = it }, "模型输出（元/百万 token）")
                }
            }

            Text(
                text = "隐私提示：API Key 保存在本机应用私有目录。只有复杂账目需要大模型解析时，应用才会发送账目文本。",
                style = MaterialTheme.typography.labelSmall,
                color = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VoiceRateField(value: String, onValueChange: (String) -> Unit, label: String) {
    LedgerTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}
