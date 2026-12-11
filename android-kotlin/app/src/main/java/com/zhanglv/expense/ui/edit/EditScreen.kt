package com.zhanglv.expense.ui.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.data.ReceiptStore
import com.zhanglv.expense.data.VoiceSettings
import com.zhanglv.expense.domain.DateUtil
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.domain.VoiceDraftBatch
import com.zhanglv.expense.speech.VoiceExpenseService
import com.zhanglv.expense.speech.VoiceDraftHolder
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzCrtScreen
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.ZzzPanelShape
import com.zhanglv.expense.ui.home.ZzzSlotShape
import com.zhanglv.expense.ui.home.zzzWallpaper
import com.zhanglv.expense.ui.theme.LedgerActionBar
import com.zhanglv.expense.ui.theme.LedgerButton
import com.zhanglv.expense.ui.theme.LedgerChip
import com.zhanglv.expense.ui.theme.LedgerDialog
import com.zhanglv.expense.ui.theme.LedgerOutlineButton
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.LedgerTopBar
import com.zhanglv.expense.ui.theme.ZzzCircleIconButton
import com.zhanglv.expense.ui.theme.ZzzMonoTagStyle
import com.zhanglv.expense.ui.theme.ZzzSegmentedRail
import com.zhanglv.expense.ui.theme.isZzzTheme
import com.zhanglv.expense.ui.voice.VoiceCaptureDialog
import com.zhanglv.expense.ui.voice.VoiceMicIcon
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditScreen(
    repository: LedgerRepository,
    receiptStore: ReceiptStore,
    recordId: Long,
    onBack: () -> Unit,
    voiceSettings: VoiceSettings? = null,
    voiceDraftHolder: VoiceDraftHolder? = null,
    voiceExpenseService: VoiceExpenseService? = null,
    onReviewVoiceBatch: (VoiceDraftBatch) -> Unit,
    onOpenVoiceSettings: () -> Unit = {},
    viewModel: EditViewModel = viewModel(
        key = "edit-$recordId",
        factory = EditViewModelFactory(
            repository = repository,
            recordId = recordId,
            initialVoiceDraft = remember(recordId) {
                if (recordId <= 0) voiceDraftHolder?.take()?.drafts?.singleOrNull() else null
            }
        )
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    val zzz = isZzzTheme
    val voiceAvailable = !state.isEditing && voiceSettings != null && voiceExpenseService != null

    LaunchedEffect(state.finished) {
        if (state.finished) onBack()
    }

    Scaffold(
        topBar = {
            LedgerTopBar(
                title = if (state.isEditing) "编辑账目" else "记一笔",
                subtitle = if (state.isEditing) "HDD // EDIT" else "HDD // NEW",
                onBack = onBack,
                actions = {
                    if (voiceAvailable) {
                        if (zzz) {
                            ZzzCircleIconButton(onClick = { showVoiceDialog = true }) {
                                VoiceMicIcon(
                                    tint = ZzzAcidGreen,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        } else {
                            IconButton(onClick = { showVoiceDialog = true }) {
                                VoiceMicIcon(
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            LedgerActionBar() {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.isEditing) {
                        LedgerOutlineButton(
                            onClick = { showDeleteConfirm = true },
                            enabled = !state.saving
                        ) {
                            Text("删除", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    LedgerButton(
                        modifier = Modifier.weight(1f),
                        onClick = viewModel::save,
                        enabled = !state.saving
                    ) {
                        Text(if (state.saving) "保存中…" else "保存")
                    }
                }
            }
        }
    ) { innerPadding ->
        if (state.loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (zzz) Modifier.zzzWallpaper() else Modifier)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                state.voiceHint?.let { hint ->
                    if (zzz) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(ZzzSlotShape)
                                .background(ZzzCrtScreen)
                                .border(1.dp, ZzzAcidGreen.copy(alpha = 0.55f), ZzzSlotShape)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "VOICE",
                                style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                                color = ZzzAcidGreen
                            )
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = ZzzInkWhite,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = viewModel::dismissVoiceHint) {
                                Text("知道了")
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = hint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = viewModel::dismissVoiceHint) {
                                    Text("关闭")
                                }
                            }
                        }
                    }
                }
                if (zzz) {
                    ZzzSegmentedRail(
                        options = listOf(
                            TxType.EXPENSE to "支出",
                            TxType.INCOME to "收入"
                        ),
                        selected = state.type,
                        onSelect = viewModel::setType,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TxType.entries.forEach { type ->
                            LedgerChip(
                                selected = state.type == type,
                                onClick = { viewModel.setType(type) },
                                label = { Text(if (type == TxType.EXPENSE) "支出" else "收入") }
                            )
                        }
                    }
                }

                LedgerTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.amountText,
                    onValueChange = viewModel::setAmount,
                    label = "金额（元）",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LedgerSectionLabel(
                        text = "分类",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(if (isZzzTheme) 6.dp else 0.dp)
                    ) {
                        state.categories.forEach { category ->
                            LedgerChip(
                                selected = state.selectedCategoryId == category.id,
                                onClick = { viewModel.selectCategory(category.id) },
                                label = { Text(category.name) }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LedgerSectionLabel(
                        text = "日期",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LedgerOutlineButton(onClick = { showDatePicker = true }) {
                        Text(DateUtil.formatDate(state.date))
                    }
                }

                LedgerTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.note,
                    onValueChange = viewModel::setNote,
                    label = "备注（可选）",
                    minLines = 2
                )

                if (state.isEditing && state.recordId > 0) {
                    ReceiptAttachmentsSection(
                        transactionId = state.recordId,
                        receipts = state.receipts,
                        receiptStore = receiptStore,
                        error = state.receiptError,
                        onAdd = viewModel::addReceipt,
                        onRemove = viewModel::removeReceipt
                    )
                }

                if (state.error != null) {
                    Text(
                        text = state.error.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        RecordDatePicker(state.date, viewModel::setDate, onDismiss = { showDatePicker = false })
    }

    if (showDeleteConfirm) {
        LedgerDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = "删除这笔账目？",
            destructive = true,
            text = { Text("删除后不可恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.delete()
                    }
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
            }
        )
    }

    if (showVoiceDialog && voiceSettings != null && voiceExpenseService != null) {
        VoiceCaptureDialog(
            voiceSettings = voiceSettings,
            voiceExpenseService = voiceExpenseService,
            repository = repository,
            onDraftsReady = { batch ->
                showVoiceDialog = false
                val single = batch.drafts.singleOrNull()
                if (single != null) viewModel.applyVoiceDraft(single) else onReviewVoiceBatch(batch)
            },
            onOpenSettings = onOpenVoiceSettings,
            onDismiss = { showVoiceDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecordDatePicker(date: LocalDate, onDateSelected: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        yearRange = minOf(1900, date.year)..maxOf(2100, date.year)
    )
    DatePickerDialog(
        shape = if (isZzzTheme) ZzzPanelShape else DatePickerDefaults.shape,
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    onDismiss()
                }
            ) { Text("确定") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    ) {
        DatePicker(state = pickerState)
    }
}
