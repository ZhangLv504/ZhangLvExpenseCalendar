package com.zhanglv.expense.ui.voice

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryRecord
import com.zhanglv.expense.domain.DateUtil
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.speech.VoiceDraftHolder
import com.zhanglv.expense.ui.edit.RecordDatePicker
import com.zhanglv.expense.ui.theme.LedgerActionBar
import com.zhanglv.expense.ui.theme.LedgerButton
import com.zhanglv.expense.ui.theme.LedgerChip
import com.zhanglv.expense.ui.theme.LedgerOutlineButton
import com.zhanglv.expense.ui.theme.LedgerPanel
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.LedgerTopBar

@Composable
internal fun VoiceBatchScreen(
    repository: LedgerRepository,
    draftHolder: VoiceDraftHolder,
    onBack: () -> Unit
) {
    val factory = remember { VoiceBatchViewModelFactory(repository, draftHolder.take()) }
    val viewModel: VoiceBatchViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var editingId by rememberSaveable { mutableStateOf<Int?>(null) }

    BackHandler(enabled = state.saving || state.saved) {}
    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }
    LaunchedEffect(state.invalidItemId) {
        val id = state.invalidItemId ?: return@LaunchedEffect
        val index = state.items.indexOfFirst { it.id == id }
        if (index >= 0) {
            editingId = id
            listState.scrollToItem(index + 1)
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            LedgerTopBar(title = "核对语音账单", onBack = { if (!state.saving && !state.saved) onBack() })
        },
        bottomBar = {
            LedgerActionBar {
                Column(
                    modifier = Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    LedgerButton(
                        onClick = viewModel::save,
                        enabled = state.items.isNotEmpty() && !state.saving && !state.saved,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.saving) "正在保存…" else "保存 ${state.items.size} 笔")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.rawText.isNotBlank()) {
                        Text("录入原文", style = MaterialTheme.typography.labelLarge)
                        Text(state.rawText, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (state.loading) {
                        CircularProgressIndicator()
                    } else if (state.items.isEmpty() && state.error == null) {
                        Text("没有待保存的账单")
                    }
                }
            }
            itemsIndexed(state.items, key = { _, item -> item.id }) { index, item ->
                VoiceBatchCard(
                    number = index + 1,
                    item = item,
                    categories = state.categories.filter { it.type == item.type },
                    expanded = editingId == item.id,
                    enabled = !state.saving && !state.saved,
                    onToggle = { editingId = if (editingId == item.id) null else item.id },
                    onChange = viewModel::updateItem,
                    onRemove = { viewModel.removeItem(item.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceBatchCard(
    number: Int,
    item: VoiceBatchItem,
    categories: List<CategoryRecord>,
    expanded: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
    onChange: (VoiceBatchItem) -> Unit,
    onRemove: () -> Unit
) {
    val typeLabel = if (item.type == TxType.EXPENSE) "支出" else "收入"
    val categoryLabel = categories.firstOrNull { it.id == item.categoryId }?.name ?: "待选分类"
    val amountLabel = item.amountText.takeIf { it.isNotBlank() }?.let { "¥$it" } ?: "待填金额"
    var datePickerOpen by rememberSaveable { mutableStateOf(false) }

    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$number. $typeLabel $amountLabel",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onToggle, enabled = enabled) { Text(if (expanded) "收起" else "编辑") }
                TextButton(onClick = onRemove, enabled = enabled) { Text("移除") }
            }
            Text("$categoryLabel · ${DateUtil.formatDate(item.date)}", style = MaterialTheme.typography.bodyMedium)
            if (!expanded && item.note.isNotBlank()) {
                Text(item.note, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (item.warnings.isNotEmpty()) {
                Text(
                    item.warnings.joinToString("；", prefix = "识别提示："),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (expanded && enabled) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TxType.entries.forEach { type ->
                        LedgerChip(
                            selected = item.type == type,
                            onClick = { if (item.type != type) onChange(item.copy(type = type, categoryId = null)) },
                            label = { Text(if (type == TxType.EXPENSE) "支出" else "收入") }
                        )
                    }
                }
                LedgerTextField(
                    value = item.amountText,
                    onValueChange = { onChange(item.copy(amountText = it)) },
                    label = "金额（元）",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                Text("分类", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { category ->
                        LedgerChip(
                            selected = item.categoryId == category.id,
                            onClick = { onChange(item.copy(categoryId = category.id)) },
                            label = { Text(category.name) }
                        )
                    }
                }
                LedgerOutlineButton(onClick = { datePickerOpen = true }) {
                    Text("日期 ${DateUtil.formatDate(item.date)}")
                }
                LedgerTextField(
                    value = item.note,
                    onValueChange = { onChange(item.copy(note = it)) },
                    label = "备注（可选）",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (datePickerOpen && expanded && enabled) {
        RecordDatePicker(
            date = item.date,
            onDateSelected = { onChange(item.copy(date = it)) },
            onDismiss = { datePickerOpen = false }
        )
    }
}
