package com.zhanglv.expense.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.TransactionRecord
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.ui.theme.LocalThemePalette
import com.zhanglv.expense.ui.theme.components.AmountText
import com.zhanglv.expense.ui.theme.components.AppScaffold
import com.zhanglv.expense.ui.theme.components.DayHeader
import com.zhanglv.expense.ui.theme.components.EmptyState
import com.zhanglv.expense.ui.theme.components.HeaderAction
import com.zhanglv.expense.ui.theme.components.MetricCard
import com.zhanglv.expense.ui.theme.components.PrimaryButton
import com.zhanglv.expense.ui.theme.components.ThemeBackdrop
import com.zhanglv.expense.ui.theme.components.ThemeChip
import com.zhanglv.expense.ui.theme.components.ThemeTextField
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(
    repository: LedgerRepository,
    onAddRecord: () -> Unit,
    onEditRecord: (Long) -> Unit,
    onManageCategories: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenCalendar: (year: Int, month: Int) -> Unit,
    onOpenStats: (year: Int, month: Int) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(repository))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val canGoNext by viewModel.canGoNextMonth.collectAsStateWithLifecycle()
    val searchText by viewModel.searchKeyword.collectAsStateWithLifecycle()
    val filterType by viewModel.filterType.collectAsStateWithLifecycle()
    var menuExpanded by remember { mutableStateOf(false) }
    val palette = LocalThemePalette.current

    AppScaffold(
        title = "张律记账",
        actions = {
            HeaderAction(text = "日历") { onOpenCalendar(state.year, state.month) }
            HeaderAction(text = "统计") { onOpenStats(state.year, state.month) }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "更多",
                        tint = palette.onSurface
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = palette.surface
                ) {
                    DropdownMenuItem(
                        text = { Text("主题风格") },
                        onClick = {
                            menuExpanded = false
                            onOpenTheme()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("分类管理") },
                        onClick = {
                            menuExpanded = false
                            onManageCategories()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("备份与恢复") },
                        onClick = {
                            menuExpanded = false
                            onOpenBackup()
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 页头区：月份、净额、收支两卡与主操作；装饰只画在底层，正文保持实底。
            ThemeBackdrop(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MonthNavigator(
                        year = state.year,
                        month = state.month,
                        canGoNext = canGoNext,
                        onPrevious = viewModel::previousMonth,
                        onNext = viewModel::nextMonth
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "本月净额",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.onSurfaceVariant
                        )
                        AmountText(
                            text = state.balanceText,
                            color = if (state.balanceText.startsWith("-")) {
                                palette.error
                            } else {
                                palette.onSurface
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard(
                            modifier = Modifier.weight(1f),
                            label = "收入",
                            value = state.incomeText,
                            valueColor = palette.primary
                        )
                        MetricCard(
                            modifier = Modifier.weight(1f),
                            label = "支出",
                            value = state.expenseText,
                            valueColor = palette.error
                        )
                    }
                    PrimaryButton(
                        text = "记一笔",
                        onClick = onAddRecord,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            ThemeTextField(
                value = searchText,
                onValueChange = viewModel::setSearchKeyword,
                label = "搜索",
                placeholder = "搜索分类或备注",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchKeyword("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "清空搜索")
                        }
                    }
                }
            )

            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeChip(
                    text = "全部",
                    selected = filterType == HomeViewModel.TYPE_ALL,
                    onClick = { viewModel.setFilterType(HomeViewModel.TYPE_ALL) }
                )
                ThemeChip(
                    text = "支出",
                    selected = filterType == TxType.EXPENSE.code,
                    onClick = { viewModel.setFilterType(TxType.EXPENSE.code) }
                )
                ThemeChip(
                    text = "收入",
                    selected = filterType == TxType.INCOME.code,
                    onClick = { viewModel.setFilterType(TxType.INCOME.code) }
                )
            }

            if (state.days.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        text = if (state.monthEmpty) {
                            "本月暂无账目\n点击「记一笔」开始记录"
                        } else {
                            "没有符合条件的账目"
                        },
                        actionLabel = if (state.monthEmpty) "记一笔" else null,
                        onAction = if (state.monthEmpty) onAddRecord else null
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    state.days.forEach { day ->
                        item(key = "day-${day.date}") {
                            DayHeader(label = dayLabel(day.date)) {
                                if (day.incomeCents > 0) {
                                    Text(
                                        text = "收 ${day.incomeText}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.onSurfaceVariant
                                    )
                                }
                                if (day.expenseCents > 0) {
                                    Text(
                                        text = "支 ${day.expenseText}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        items(day.records, key = { "tx-${it.id}" }) { record ->
                            RecordRow(record = record, onClick = { onEditRecord(record.id) })
                            HorizontalDivider(color = palette.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthNavigator(
    year: Int,
    month: Int,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val palette = LocalThemePalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrevious) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowLeft,
                contentDescription = "上个月",
                tint = palette.onSurface
            )
        }
        Text(
            text = "${year}年${month}月",
            style = MaterialTheme.typography.titleMedium,
            color = palette.onSurface
        )
        IconButton(onClick = onNext, enabled = canGoNext) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "下个月",
                tint = if (canGoNext) palette.onSurface else palette.outline
            )
        }
    }
}

@Composable
private fun RecordRow(record: TransactionRecord, onClick: () -> Unit) {
    val palette = LocalThemePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = record.categoryName,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.onSurface
            )
            if (record.note.isNotBlank()) {
                Text(
                    text = record.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        AmountText(
            text = record.signedAmountText,
            color = if (record.type == TxType.EXPENSE) palette.error else palette.primary
        )
    }
}

private fun dayLabel(date: LocalDate): String {
    val weekday: DayOfWeek = date.dayOfWeek
    val weekdayText = weekday.getDisplayName(TextStyle.SHORT, Locale.CHINA)
    return String.format(
        Locale.CHINA,
        "%d月%02d日 %s",
        date.monthValue,
        date.dayOfMonth,
        weekdayText
    )
}
