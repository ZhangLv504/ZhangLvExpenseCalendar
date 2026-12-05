package com.zhanglv.expense.ui.edit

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.DateUtil
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.ui.theme.LocalThemePalette
import com.zhanglv.expense.ui.theme.components.AppScaffold
import com.zhanglv.expense.ui.theme.components.PrimaryButton
import com.zhanglv.expense.ui.theme.components.SecondaryButton
import com.zhanglv.expense.ui.theme.components.ThemeAlertDialog
import com.zhanglv.expense.ui.theme.components.ThemeChip
import com.zhanglv.expense.ui.theme.components.ThemeTextField
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditScreen(
    repository: LedgerRepository,
    recordId: Long,
    onBack: () -> Unit,
    viewModel: EditViewModel = viewModel(
        key = "edit-$recordId",
        factory = EditViewModelFactory(repository, recordId)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val palette = LocalThemePalette.current

    LaunchedEffect(state.finished) {
        if (state.finished) onBack()
    }

    AppScaffold(
        title = if (state.isEditing) "编辑账目" else "记一笔",
        onBack = onBack,
        bottomBar = {
            // 保存栏固定在底部，键盘弹出时仍完整可见可点。
            Surface(color = palette.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.isEditing) {
                        SecondaryButton(
                            text = "删除",
                            onClick = { showDeleteConfirm = true },
                            enabled = !state.saving,
                            textColor = palette.error
                        )
                    }
                    PrimaryButton(
                        text = if (state.saving) "保存中…" else "保存",
                        onClick = viewModel::save,
                        enabled = !state.saving,
                        modifier = Modifier.weight(1f)
                    )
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
                CircularProgressIndicator(color = palette.primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TxType.entries.forEach { type ->
                        ThemeChip(
                            text = if (type == TxType.EXPENSE) "支出" else "收入",
                            selected = state.type == type,
                            onClick = { viewModel.setType(type) }
                        )
                    }
                }

                ThemeTextField(
                    value = state.amountText,
                    onValueChange = viewModel::setAmount,
                    label = "金额（元）",
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Decimal
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "分类",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.categories.forEach { category ->
                            ThemeChip(
                                text = category.name,
                                selected = state.selectedCategoryId == category.id,
                                onClick = { viewModel.selectCategory(category.id) }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "日期",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.onSurfaceVariant
                    )
                    SecondaryButton(
                        text = DateUtil.formatDate(state.date),
                        onClick = { showDatePicker = true }
                    )
                }

                ThemeTextField(
                    value = state.note,
                    onValueChange = viewModel::setNote,
                    label = "备注（可选）",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    minLines = 2
                )

                if (state.error != null) {
                    Text(
                        text = state.error.orEmpty(),
                        color = palette.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.date
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = palette.surface),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            viewModel.setDate(picked)
                        }
                        showDatePicker = false
                    }
                ) { Text("确定", color = palette.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("取消", color = palette.onSurfaceVariant)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(containerColor = palette.surface)
            )
        }
    }

    if (showDeleteConfirm) {
        ThemeAlertDialog(
            title = "删除这笔账目？",
            text = "删除后不可恢复。",
            confirmLabel = "删除",
            confirmColor = palette.error,
            onConfirm = {
                showDeleteConfirm = false
                viewModel.delete()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}
