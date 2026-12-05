package com.zhanglv.expense.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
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
import com.zhanglv.expense.ui.home.ZzzAcidGreenStripe
import com.zhanglv.expense.ui.home.ZzzBorderHard
import com.zhanglv.expense.ui.home.ZzzBorderMetal
import com.zhanglv.expense.ui.home.ZzzBorderMuted
import com.zhanglv.expense.ui.home.ZzzCategoryBadge
import com.zhanglv.expense.ui.home.ZzzInkMuted
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.ZzzRecessed
import com.zhanglv.expense.ui.home.ZzzSignalOrange
import com.zhanglv.expense.ui.home.ZzzSlotShape
import com.zhanglv.expense.ui.home.ZzzSurface
import com.zhanglv.expense.ui.home.rememberZzzStripePhase
import com.zhanglv.expense.ui.home.zzzDiagonalStripes
import com.zhanglv.expense.ui.home.zzzWallpaper
import com.zhanglv.expense.ui.theme.LedgerPanel
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTopBar
import com.zhanglv.expense.ui.theme.ZzzDisplayStyle
import com.zhanglv.expense.ui.theme.ZzzEmptyState
import com.zhanglv.expense.ui.theme.ZzzItalicDisplayStyle
import com.zhanglv.expense.ui.theme.ZzzMonthPill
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
                subtitle = "INTER-KNOT // SCHEDULE",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        val zzz = isZzzTheme
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (zzz) Modifier.zzzWallpaper() else Modifier)
                .padding(innerPadding)
        ) {
            if (zzz) {
                ZzzMonthPill(
                    text = "${state.year}年${state.month}月",
                    canGoNext = canGoNext,
                    onPrevious = viewModel::previousMonth,
                    onNext = viewModel::nextMonth,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                        .padding(vertical = 10.dp)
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

            if (zzz) {
                LedgerPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        WeekdayHeader()
                        CalendarGrid(state = state, onSelectDay = viewModel::selectDay)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                WeekdayHeader()
                CalendarGrid(state = state, onSelectDay = viewModel::selectDay)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            val selected = state.selectedDay
            if (selected == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (zzz) {
                        ZzzEmptyState(text = "点击日期查看当天明细")
                    } else {
                        Text(
                            text = "点击日期查看当天明细",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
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
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (zzz) {
                            ZzzEmptyState(text = "当天没有账目")
                        } else {
                            Text(
                                text = "当天没有账目",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = if (zzz) PaddingValues(vertical = 4.dp) else PaddingValues(0.dp)
                    ) {
                        items(state.selectedRecords, key = { it.id }) { record ->
                            DayRecordRow(record)
                            if (!zzz) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekdayHeader() {
    val zzz = isZzzTheme
    val labels = listOf("一", "二", "三", "四", "五", "六", "日")
    Row(
        modifier = if (zzz) {
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .clip(ZzzSlotShape)
                .background(ZzzSurface)
                .border(1.dp, ZzzBorderMuted, ZzzSlotShape)
                .padding(vertical = 8.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        }
    ) {
        labels.forEachIndexed { index, label ->
            Text(
                modifier = Modifier.weight(1f),
                text = label,
                style = if (zzz) {
                    ZzzDisplayStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold)
                } else {
                    MaterialTheme.typography.labelSmall
                },
                color = when {
                    zzz && index >= 5 -> ZzzSignalOrange
                    zzz -> ZzzInkMuted
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CalendarGrid(state: CalendarUiState, onSelectDay: (Int) -> Unit) {
    val zzz = isZzzTheme
    val stripePhase = if (zzz) rememberZzzStripePhase() else 0f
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
                            stripePhase = stripePhase,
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
    stripePhase: Float,
    onClick: () -> Unit
) {
    val zzz = isZzzTheme
    val colors = MaterialTheme.colorScheme
    val hasActivity = day.expenseCents > 0 || day.incomeCents > 0
    val cellShape = if (zzz) RoundedCornerShape(10.dp) else RoundedCornerShape(8.dp)
    val selectedInk = if (zzz && selected) ZzzBorderHard else null
    val cellBg = when {
        selected && zzz -> ZzzAcidGreen
        selected -> colors.primaryContainer
        zzz && hasActivity -> ZzzSurface
        zzz -> ZzzRecessed
        else -> Color.Transparent
    }
    Box(
        modifier = modifier
            .height(68.dp)
            .padding(2.dp)
            .clip(cellShape)
            .background(cellBg)
            .then(
                if (zzz && selected) {
                    Modifier.zzzDiagonalStripes(
                        stripeColor = ZzzAcidGreenStripe,
                        spacing = 8.dp,
                        strokeWidth = 3.dp,
                        phase = stripePhase
                    )
                } else {
                    Modifier
                }
            )
            .then(
                if (zzz) {
                    val borderColor = when {
                        selected -> ZzzInkWhite
                        hasActivity -> ZzzBorderMetal
                        else -> ZzzBorderMuted.copy(alpha = 0.6f)
                    }
                    Modifier.border(if (selected) 1.5.dp else 1.dp, borderColor, cellShape)
                } else {
                    Modifier
                }
            )
            .selectable(selected = selected, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (zzz && hasActivity && !selected) {
            val dotColor = if (day.expenseCents > 0) ZzzSignalOrange else ZzzAcidGreen
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(5.dp)
                    .background(dotColor, CircleShape)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.day.toString(),
                style = if (zzz) {
                    ZzzDisplayStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                } else {
                    MaterialTheme.typography.labelMedium
                },
                color = when {
                    selectedInk != null -> selectedInk
                    zzz && hasActivity -> ZzzInkWhite
                    zzz -> ZzzInkMuted
                    else -> LocalContentColor.current
                }
            )
            if (day.expenseCents > 0) {
                Text(
                    text = "-${day.expenseText}",
                    color = when {
                        selectedInk != null -> selectedInk
                        zzz -> ZzzSignalOrange
                        else -> colors.error
                    },
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
            if (day.incomeCents > 0) {
                Text(
                    text = "+${day.incomeText}",
                    color = when {
                        selectedInk != null -> selectedInk
                        zzz -> ZzzAcidGreen
                        else -> colors.primary
                    },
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
    val zzz = isZzzTheme
    val expense = record.type == TxType.EXPENSE
    Row(
        modifier = if (zzz) {
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(ZzzSlotShape)
                .background(ZzzSurface)
                .border(1.dp, ZzzBorderMuted, ZzzSlotShape)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (zzz) 10.dp else 0.dp)
    ) {
        if (zzz) ZzzCategoryBadge(record.categoryName, !expense)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = record.categoryName,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (zzz) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (zzz) ZzzInkWhite else MaterialTheme.colorScheme.onSurface
            )
            if (record.note.isNotBlank()) {
                Text(
                    text = record.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = record.signedAmountText,
            style = if (zzz) {
                ZzzItalicDisplayStyle.copy(fontSize = 16.sp, fontFeatureSettings = "tnum")
            } else {
                MaterialTheme.typography.bodyLarge
            },
            color = when {
                zzz && expense -> ZzzSignalOrange
                zzz -> ZzzAcidGreen
                expense -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.primary
            }
        )
    }
}
