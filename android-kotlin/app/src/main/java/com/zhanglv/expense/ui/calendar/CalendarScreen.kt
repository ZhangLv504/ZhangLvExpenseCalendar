package com.zhanglv.expense.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.TransactionRecord
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzCategoryBadge
import com.zhanglv.expense.ui.home.ZzzMonthSticker
import com.zhanglv.expense.ui.home.ZzzTabStickerShape
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTopBar
import com.zhanglv.expense.ui.theme.ZzzDisplayStyle
import com.zhanglv.expense.ui.theme.ZzzPanelInk
import com.zhanglv.expense.ui.theme.isZzzTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    repository: LedgerRepository,
    year: Int,
    month: Int,
    onBack: () -> Unit,
    viewModel: CalendarViewModel = viewModel(
        key = "calendar-$year-$month",
        factory = CalendarViewModelFactory(repository, year, month)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val canGoNext by viewModel.canGoNextMonth.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            LedgerTopBar(
                title = "日历",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isZzzTheme) {
                ZzzMonthSticker(
                    text = "${state.year}年${state.month}月",
                    canGoNext = canGoNext,
                    onPrevious = viewModel::previousMonth,
                    onNext = viewModel::nextMonth,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                        .padding(vertical = 8.dp)
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = viewModel::previousMonth) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上个月")
                    }
                    Text(
                        text = "${state.year}年${state.month}月",
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(onClick = viewModel::nextMonth, enabled = canGoNext) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下个月")
                    }
                }
            }

            WeekdayHeader()
            CalendarGrid(state = state, onSelectDay = viewModel::selectDay)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            val selected = state.selectedDay
            if (selected == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "点击日期查看当天明细",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LedgerSectionLabel(
                        text = String.format(Locale.CHINA, "%d月%02d日", state.month, selected),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "收 ${state.selectedIncomeText} · 支 ${state.selectedExpenseText}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.selectedRecords.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "当天没有账目",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(state.selectedRecords, key = { it.id }) { record ->
                            DayRecordRow(record)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekdayHeader() {
    val labels = listOf("一", "二", "三", "四", "五", "六", "日")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        labels.forEach { label ->
            Text(
                modifier = Modifier.weight(1f),
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CalendarGrid(state: CalendarUiState, onSelectDay: (Int) -> Unit) {
    val totalCells = state.leadingBlanks + state.days.size
    val rows = if (totalCells == 0) 0 else (totalCells + 6) / 7
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        repeat(rows) { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val index = row * 7 + column - state.leadingBlanks
                    val day = state.days.getOrNull(index)
                    if (day == null) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                        )
                    } else {
                        DayCell(
                            modifier = Modifier.weight(1f),
                            day = day,
                            selected = state.selectedDay == day.day,
                            onClick = { onSelectDay(day.day) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    modifier: Modifier,
    day: CalendarDay,
    selected: Boolean,
    onClick: () -> Unit
) {
    val zzz = isZzzTheme
    val colors = MaterialTheme.colorScheme
    val selectionColor = if (zzz) ZzzAcidGreen else colors.primaryContainer
    val selectedInk = if (zzz && selected) Color.Black else null
    Box(
        modifier = modifier
            .height(68.dp)
            .padding(2.dp)
            .clip(if (zzz) ZzzTabStickerShape else RoundedCornerShape(8.dp))
            .background(
                when {
                    selected -> selectionColor
                    zzz -> ZzzPanelInk
                    else -> Color.Transparent
                }
            )
            .selectable(selected = selected, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.day.toString(),
                style = if (zzz) ZzzDisplayStyle.copy(fontSize = 14.sp) else MaterialTheme.typography.labelMedium,
                color = selectedInk ?: LocalContentColor.current
            )
            if (day.expenseCents > 0) {
                Text(
                    text = "-${day.expenseText}",
                    color = selectedInk ?: colors.error,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
            if (day.incomeCents > 0) {
                Text(
                    text = "+${day.incomeText}",
                    color = selectedInk ?: colors.primary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

@Composable
private fun DayRecordRow(record: TransactionRecord) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isZzzTheme) 10.dp else 0.dp)
    ) {
        if (isZzzTheme) ZzzCategoryBadge(record.categoryName, record.type == TxType.INCOME)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = record.categoryName,
                style = MaterialTheme.typography.bodyLarge
            )
            if (record.note.isNotBlank()) {
                Text(
                    text = record.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = record.signedAmountText,
            style = MaterialTheme.typography.bodyLarge,
            color = if (record.type == TxType.EXPENSE) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            }
        )
    }
}
