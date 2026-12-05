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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.zhanglv.expense.ui.home.ZzzPanelShape
import com.zhanglv.expense.ui.home.zzzWallpaper
import com.zhanglv.expense.ui.theme.LedgerActionBar
import com.zhanglv.expense.ui.theme.LedgerButton
import com.zhanglv.expense.ui.theme.LedgerChip
import com.zhanglv.expense.ui.theme.LedgerDialog
import com.zhanglv.expense.ui.theme.LedgerOutlineButton
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.LedgerTopBar
import com.zhanglv.expense.ui.theme.ZzzSegmentedRail
import com.zhanglv.expense.ui.theme.isZzzTheme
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

    LaunchedEffect(state.finished) {
        if (state.finished) onBack()
    }

    Scaffold(
        topBar = {
            LedgerTopBar(
                title = if (state.isEditing) "编辑账目" else "记一笔",
                subtitle = if (state.isEditing) "HDD // EDIT" else "HDD // NEW",
                onBack = onBack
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
                    .then(if (isZzzTheme) Modifier.zzzWallpaper() else Modifier)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isZzzTheme) {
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
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.date
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            shape = if (isZzzTheme) ZzzPanelShape else DatePickerDefaults.shape,
            onDismissRequest = { showDatePicker = false },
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
                ) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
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
}
