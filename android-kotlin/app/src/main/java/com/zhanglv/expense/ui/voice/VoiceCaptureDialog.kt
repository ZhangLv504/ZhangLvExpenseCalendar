package com.zhanglv.expense.ui.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.data.VoiceSettings
import com.zhanglv.expense.domain.VoiceDraft
import com.zhanglv.expense.domain.VoiceDraftBatch
import com.zhanglv.expense.domain.VoiceUsageRecorder
import com.zhanglv.expense.speech.AudioRecorder
import com.zhanglv.expense.speech.VoiceExpenseService
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzAlertRed
import com.zhanglv.expense.ui.home.ZzzBorderHard
import com.zhanglv.expense.ui.home.ZzzBorderMetal
import com.zhanglv.expense.ui.home.ZzzBorderMuted
import com.zhanglv.expense.ui.home.ZzzCrtScreen
import com.zhanglv.expense.ui.home.ZzzInkMuted
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.ZzzPanelShape
import com.zhanglv.expense.ui.home.ZzzPillShape
import com.zhanglv.expense.ui.home.ZzzSignalOrange
import com.zhanglv.expense.ui.home.ZzzSlotShape
import com.zhanglv.expense.ui.home.ZzzSurface
import com.zhanglv.expense.ui.home.ZzzSurfaceHigh
import com.zhanglv.expense.ui.home.rememberZzzPulseAlpha
import com.zhanglv.expense.ui.home.zzzCrtScanlines
import com.zhanglv.expense.ui.home.zzzDiagonalStripes
import com.zhanglv.expense.ui.home.zzzHardShadow
import com.zhanglv.expense.ui.home.zzzHardwareBorder
import com.zhanglv.expense.ui.theme.LedgerButton
import com.zhanglv.expense.ui.theme.LedgerOutlineButton
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.ZzzBangbooMascot
import com.zhanglv.expense.ui.theme.ZzzBangbooMood
import com.zhanglv.expense.ui.theme.ZzzItalicDisplayStyle
import com.zhanglv.expense.ui.theme.ZzzMonoTagStyle
import com.zhanglv.expense.ui.theme.ZzzTitleShadow
import com.zhanglv.expense.ui.theme.isZzzTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

private enum class CaptureMode {
    RECORDING,
    PROCESSING,
    RESULT,
    TEXT_FALLBACK,
    ERROR
}

/** Canvas 自绘麦克风矢量图标（无需引入 material-icons-extended）。 */
@Composable
internal fun VoiceMicIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val sw = (minOf(w, h) * 0.095f).coerceAtLeast(1.6.dp.toPx())

        // 顶部收音胶囊
        val capW = w * 0.34f
        val capH = h * 0.46f
        val capL = (w - capW) / 2f
        val capT = h * 0.12f
        drawRoundRect(
            color = tint,
            topLeft = Offset(capL, capT),
            size = Size(capW, capH),
            cornerRadius = CornerRadius(capW * 0.5f, capW * 0.5f)
        )

        // U 形拾音支架弧线
        val arcW = w * 0.56f
        val arcH = h * 0.44f
        drawArc(
            color = tint,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset((w - arcW) / 2f, h * 0.27f),
            size = Size(arcW, arcH),
            style = Stroke(width = sw, cap = StrokeCap.Round)
        )

        // 底座立杆与横基座
        val stemTop = h * 0.71f
        val stemBottom = h * 0.86f
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, stemTop),
            end = Offset(w * 0.5f, stemBottom),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.33f, stemBottom),
            end = Offset(w * 0.67f, stemBottom),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceCaptureDialog(
    voiceSettings: VoiceSettings,
    voiceExpenseService: VoiceExpenseService,
    repository: LedgerRepository,
    onDraftsReady: (VoiceDraftBatch) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val zzz = isZzzTheme
    val config by voiceSettings.config.collectAsStateWithLifecycle()
    val recorder = remember(context) { AudioRecorder(context) }

    var mode by remember { mutableStateOf(CaptureMode.PROCESSING) }
    var stageText by remember { mutableStateOf("正在准备录音…") }
    var errorText by remember { mutableStateOf("") }
    var fallbackBanner by remember { mutableStateOf<String?>(null) }
    var quickText by remember { mutableStateOf("") }
    var lastRawText by remember { mutableStateOf<String?>(null) }
    var pendingStartAfterPermission by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var amplitudes by remember { mutableStateOf(List(7) { 0.2f }) }
    var activeJob by remember { mutableStateOf<Job?>(null) }
    var currentUsage by remember { mutableStateOf<VoiceUsageRecorder?>(null) }
    var completedBatch by remember { mutableStateOf<VoiceDraftBatch?>(null) }

    fun finishRecording() {
        if (mode != CaptureMode.RECORDING) return
        val result = runCatching { recorder.stopAndGetFile() }
        val (file, durationMs) = result.getOrElse { e ->
            mode = CaptureMode.ERROR
            errorText = e.message ?: "录音失败，请重试"
            return
        }
        if (durationMs < AudioRecorder.MIN_DURATION_MS) {
            file.delete()
            mode = CaptureMode.ERROR
            errorText = "说话时间太短，请重试"
            return
        }

        mode = CaptureMode.PROCESSING
        stageText = "正在本地转写语音…"
        lastRawText = null
        activeJob?.cancel()
        val usage = voiceSettings.usageHistory.start()
        currentUsage = usage
        activeJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                val categories = repository.getAllCategoriesOnce()
                val batch = voiceExpenseService.transcribeAndParse(
                    audioFile = file,
                    durationMs = durationMs,
                    config = config,
                    categories = categories,
                    usage = usage,
                    today = LocalDate.now(),
                    onStage = { stageText = it },
                    onRawText = { lastRawText = it }
                )
                completedBatch = batch
                mode = CaptureMode.RESULT
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mode = CaptureMode.ERROR
                errorText = e.message ?: "语音识别失败，请重试"
            } finally {
                // 查询分类失败时也要清理尚未交给转写服务的录音。
                file.delete()
            }
        }
    }

    fun doStartRecording() {
        runCatching {
            recorder.start()
            elapsedMs = 0L
            amplitudes = List(7) { 0.2f }
            mode = CaptureMode.RECORDING
        }.onFailure { e ->
            recorder.cancelAndDelete()
            mode = CaptureMode.ERROR
            errorText = e.message ?: "无法启动麦克风，请检查系统录音权限"
        }
    }

    fun fillOriginal(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val draft = VoiceDraft(
            rawText = clean,
            note = clean,
            warnings = listOf("已保留原文，请手动补充金额或分类")
        )
        onDraftsReady(VoiceDraftBatch(clean, listOf(draft)))
    }

    fun retryParse(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        mode = CaptureMode.PROCESSING
        stageText = "正在尝试本地解析…"
        activeJob?.cancel()
        val usage = currentUsage ?: voiceSettings.usageHistory.start().also { currentUsage = it }
        activeJob = scope.launch {
            try {
                val categories = repository.getAllCategoriesOnce()
                val batch = voiceExpenseService.parseText(
                    rawText = clean,
                    config = config,
                    categories = categories,
                    usage = usage,
                    today = LocalDate.now(),
                    onStage = { stageText = it }
                )
                completedBatch = batch
                mode = CaptureMode.RESULT
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mode = CaptureMode.ERROR
                errorText = e.message ?: "智能解析失败，可直接填入原文"
            }
        }
    }

    fun submitQuickText() {
        val clean = quickText.trim()
        if (clean.isEmpty()) {
            fallbackBanner = "请先输入账目，或用输入法麦克风录入"
            return
        }
        lastRawText = clean
        currentUsage = null
        retryParse(clean)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (pendingStartAfterPermission) {
                pendingStartAfterPermission = false
                doStartRecording()
            }
        } else {
            pendingStartAfterPermission = false
            fallbackBanner = "未授予录音权限，可使用输入法自带麦克风或打字速记"
            mode = CaptureMode.TEXT_FALLBACK
        }
    }

    fun requestOrStartRecording() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            doStartRecording()
        } else {
            pendingStartAfterPermission = true
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(Unit) {
        requestOrStartRecording()
    }

    LaunchedEffect(mode) {
        if (mode != CaptureMode.RECORDING) return@LaunchedEffect
        val startedAt = System.currentTimeMillis()
        while (isActive && mode == CaptureMode.RECORDING) {
            val nowElapsed = System.currentTimeMillis() - startedAt
            elapsedMs = nowElapsed
            val normalized = (recorder.maxAmplitude() / 16000f).coerceIn(0.15f, 1f)
            amplitudes = amplitudes.drop(1) + normalized
            if (nowElapsed >= AudioRecorder.MAX_DURATION_MS) {
                finishRecording()
                break
            }
            delay(100)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activeJob?.cancel()
            recorder.cancelAndDelete()
        }
    }

    Dialog(
        onDismissRequest = {
            activeJob?.cancel()
            recorder.cancelAndDelete()
            onDismiss()
        }
    ) {
        val headerTitle = when (mode) {
            CaptureMode.RECORDING -> "正在聆听"
            CaptureMode.PROCESSING -> "语音解析中"
            CaptureMode.RESULT -> "识别完成"
            CaptureMode.TEXT_FALLBACK -> "文字速记"
            CaptureMode.ERROR -> "语音识别提示"
        }

        val dialogContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (mode) {
                    CaptureMode.RECORDING -> {
                        val seconds = (elapsedMs / 1000L).toInt().coerceAtMost(30)
                        val timeText = String.format(Locale.US, "00:%02d / 00:30", seconds)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (zzz) {
                                        Modifier
                                            .clip(ZzzSlotShape)
                                            .background(ZzzCrtScreen)
                                            .zzzCrtScanlines()
                                            .border(1.dp, ZzzBorderMetal, ZzzSlotShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (zzz) {
                                ZzzBangbooMascot(
                                    modifier = Modifier.size(62.dp),
                                    mood = ZzzBangbooMood.ALERT,
                                    showBody = true
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    VoiceMicIcon(
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.height(34.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                amplitudes.forEach { level ->
                                    val barHeight = (10f + level * 22f).dp
                                    Box(
                                        modifier = Modifier
                                            .width(6.dp)
                                            .height(barHeight)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(
                                                if (zzz) ZzzAcidGreen else MaterialTheme.colorScheme.primary
                                            )
                                    )
                                }
                            }
                            Text(
                                text = timeText,
                                style = if (zzz) {
                                    ZzzMonoTagStyle.copy(fontSize = 13.sp)
                                } else {
                                    MaterialTheme.typography.titleSmall
                                },
                                color = if (zzz) ZzzAcidGreen else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "例如：“昨天火锅320券减50三人AA”",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    recorder.cancelAndDelete()
                                    onDismiss()
                                }
                            ) { Text("取消") }
                            TextButton(
                                onClick = {
                                    recorder.cancelAndDelete()
                                    fallbackBanner = null
                                    mode = CaptureMode.TEXT_FALLBACK
                                }
                            ) { Text("改用打字") }
                            LedgerButton(onClick = { finishRecording() }) {
                                Text("说完了")
                            }
                        }
                    }

                    CaptureMode.PROCESSING -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (zzz) {
                                ZzzBangbooMascot(
                                    modifier = Modifier.size(56.dp),
                                    mood = ZzzBangbooMood.HAPPY,
                                    showBody = true
                                )
                            }
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = if (zzz) ZzzAcidGreen else ProgressIndicatorDefaults.linearColor,
                                trackColor = if (zzz) ZzzCrtScreen else ProgressIndicatorDefaults.linearTrackColor
                            )
                            Text(
                                text = stageText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (zzz) ZzzInkWhite else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    activeJob?.cancel()
                                    onDismiss()
                                }
                            ) { Text("取消") }
                        }
                    }

                    CaptureMode.RESULT -> {
                        val batch = completedBatch
                        if (batch != null) {
                            currentUsage?.snapshot()?.let { VoiceUsageDetails(it) }
                            if (currentUsage?.snapshot()?.calls?.isNotEmpty() == true) {
                                Text("实际扣费以平台账单为准", style = MaterialTheme.typography.bodySmall)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onDismiss) { Text("取消") }
                                LedgerButton(onClick = { onDraftsReady(batch) }) {
                                    Text("核对 ${batch.drafts.size} 笔账单")
                                }
                            }
                        }
                    }

                    CaptureMode.TEXT_FALLBACK -> {
                        fallbackBanner?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LedgerTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = quickText,
                            onValueChange = { quickText = it },
                            label = "输入账目，多笔可换行",
                            minLines = 2
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TextButton(onClick = onDismiss) { Text("取消") }
                            if (!config.isLlmConfigured) {
                                TextButton(
                                    onClick = {
                                        onDismiss()
                                        onOpenSettings()
                                    }
                                ) { Text("语音设置") }
                            }
                            LedgerButton(onClick = { submitQuickText() }) {
                                Text(if (config.isLlmConfigured) "智能解析" else "快速识别")
                            }
                        }
                    }

                    CaptureMode.ERROR -> {
                        val retryText = lastRawText?.takeIf { it.isNotBlank() } ?: quickText.trim()
                        if (zzz) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ZzzBangbooMascot(
                                    modifier = Modifier.size(44.dp),
                                    mood = ZzzBangbooMood.WORRIED,
                                    showBody = true
                                )
                                Text(
                                    text = errorText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ZzzAlertRed,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Text(
                                text = errorText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        currentUsage?.snapshot()?.takeIf {
                            it.localTranscription != null || it.calls.isNotEmpty()
                        }?.let { VoiceUsageDetails(it) }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TextButton(onClick = onDismiss) { Text("关闭") }
                            TextButton(
                                onClick = {
                                    onDismiss()
                                    onOpenSettings()
                                }
                            ) { Text("语音设置") }
                            if (retryText.isNotEmpty()) {
                                LedgerOutlineButton(onClick = { fillOriginal(retryText) }) {
                                    Text("按原文填入")
                                }
                                if (config.isLlmConfigured) {
                                    TextButton(onClick = { retryParse(retryText) }) {
                                        Text("重试解析")
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        quickText = retryText
                                        fallbackBanner = "已带入识别原文，可直接修改后重新解析"
                                        mode = CaptureMode.TEXT_FALLBACK
                                    }
                                ) { Text("改用打字") }
                            } else {
                                TextButton(
                                    onClick = {
                                        fallbackBanner = null
                                        mode = CaptureMode.TEXT_FALLBACK
                                    }
                                ) { Text("改用打字") }
                            }
                            LedgerButton(onClick = { requestOrStartRecording() }) {
                                Text("重试录音")
                            }
                        }
                    }
                }
            }
        }

        if (zzz) {
            val pulse = rememberZzzPulseAlpha()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .zzzHardShadow(ZzzPanelShape, 4.dp)
                    .clip(ZzzPanelShape)
                    .background(ZzzSurface)
                    .zzzHardwareBorder(
                        shape = ZzzPanelShape,
                        outerColor = ZzzBorderHard,
                        innerColor = ZzzBorderMetal,
                        outerWidth = 2.5.dp,
                        innerWidth = 1.2.dp
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ZzzSurfaceHigh)
                        .zzzDiagonalStripes(
                            stripeColor = Color.White.copy(alpha = 0.05f),
                            spacing = 10.dp,
                            strokeWidth = 3.dp
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .background(
                                (if (mode == CaptureMode.RECORDING) ZzzSignalOrange else ZzzAcidGreen)
                                    .copy(alpha = pulse),
                                CircleShape
                            )
                    )
                    Text(
                        text = headerTitle,
                        style = ZzzItalicDisplayStyle.copy(fontSize = 18.sp, shadow = ZzzTitleShadow),
                        color = ZzzInkWhite,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(ZzzPillShape)
                            .background(ZzzCrtScreen)
                            .border(1.dp, ZzzBorderMetal, ZzzPillShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "VOICE",
                            style = ZzzMonoTagStyle.copy(fontSize = 9.sp),
                            color = ZzzAcidGreen
                        )
                    }
                }
                HorizontalDivider(color = ZzzBorderMetal, thickness = 1.dp)
                dialogContent()
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = headerTitle,
                        modifier = Modifier.padding(start = 18.dp, top = 18.dp, end = 18.dp),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                    dialogContent()
                }
            }
        }
    }
}
