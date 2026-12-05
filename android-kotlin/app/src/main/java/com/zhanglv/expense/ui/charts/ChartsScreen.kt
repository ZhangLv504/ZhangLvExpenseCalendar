package com.zhanglv.expense.ui.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryStat
import com.zhanglv.expense.domain.MonthPoint
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzBorderBright
import com.zhanglv.expense.ui.home.ZzzBorderMetal
import com.zhanglv.expense.ui.home.ZzzBorderMuted
import com.zhanglv.expense.ui.home.ZzzChartPalette
import com.zhanglv.expense.ui.home.ZzzCrtScreen
import com.zhanglv.expense.ui.home.ZzzInkMuted
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.ZzzSignalOrange
import com.zhanglv.expense.ui.home.ZzzSlotShape
import com.zhanglv.expense.ui.home.ZzzSurface
import com.zhanglv.expense.ui.home.zzzCrtScanlines
import com.zhanglv.expense.ui.home.zzzViewfinderCorners
import com.zhanglv.expense.ui.home.zzzWallpaper
import com.zhanglv.expense.ui.theme.LedgerPanel
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTopBar
import com.zhanglv.expense.ui.theme.isZzzTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartsScreen(
    repository: LedgerRepository,
    year: Int,
    month: Int,
    onBack: () -> Unit,
    viewModel: ChartsViewModel = viewModel(
        key = "charts-$year-$month",
        factory = ChartsViewModelFactory(repository, year, month)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            LedgerTopBar(
                title = "图表",
                subtitle = "HDD // ANALYTICS",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isZzzTheme) Modifier.zzzWallpaper() else Modifier)
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item { TrendCard(state.trend) }
            item { DailyExpenseCard(state.dailyExpenseCents) }
            item { CategoryPieCard(state.categories) }
        }
    }
}

@Composable
private fun ChartCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    LedgerPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LedgerSectionLabel(title)
            content()
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val zzz = isZzzTheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, if (zzz) RoundedCornerShape(3.dp) else CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TrendCard(points: List<MonthPoint>) {
    val zzz = isZzzTheme
    val incomeColor = if (zzz) ZzzAcidGreen else MaterialTheme.colorScheme.primary
    val expenseColor = if (zzz) ZzzSignalOrange else MaterialTheme.colorScheme.error
    val labelColor = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant

    ChartCard(title = "近 ${points.size} 个月收支") {
        if (points.isEmpty() || points.all { it.incomeCents == 0L && it.expenseCents == 0L }) {
            EmptyHint("暂无数据")
        } else {
            val chartCanvas: @Composable () -> Unit = {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    if (zzz) {
                        val gridColor = ZzzBorderMuted.copy(alpha = 0.7f)
                        listOf(0.25f, 0.5f, 0.75f).forEach { fraction ->
                            val y = size.height * fraction
                            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                        }
                    }
                    val maxValue = maxOf(
                        points.maxOf { it.incomeCents },
                        points.maxOf { it.expenseCents }
                    ).coerceAtLeast(1L).toFloat()
                    val groupWidth = size.width / points.size
                    val barWidth = groupWidth * 0.26f
                    val gap = 2.dp.toPx()
                    val corner = CornerRadius(4.dp.toPx())
                    points.forEachIndexed { index, point ->
                        val centerX = groupWidth * index + groupWidth / 2f
                        val incomeHeight = point.incomeCents / maxValue * size.height
                        val expenseHeight = point.expenseCents / maxValue * size.height
                        if (incomeHeight > 0f) {
                            if (zzz) {
                                drawRoundRect(
                                    color = incomeColor,
                                    topLeft = Offset(centerX - barWidth - gap, size.height - incomeHeight),
                                    size = Size(barWidth, incomeHeight),
                                    cornerRadius = corner
                                )
                            } else {
                                drawRect(
                                    color = incomeColor,
                                    topLeft = Offset(centerX - barWidth - gap, size.height - incomeHeight),
                                    size = Size(barWidth, incomeHeight)
                                )
                            }
                        }
                        if (expenseHeight > 0f) {
                            if (zzz) {
                                drawRoundRect(
                                    color = expenseColor,
                                    topLeft = Offset(centerX + gap, size.height - expenseHeight),
                                    size = Size(barWidth, expenseHeight),
                                    cornerRadius = corner
                                )
                            } else {
                                drawRect(
                                    color = expenseColor,
                                    topLeft = Offset(centerX + gap, size.height - expenseHeight),
                                    size = Size(barWidth, expenseHeight)
                                )
                            }
                        }
                    }
                }
            }
            if (zzz) {
                ZzzChartMonitor { chartCanvas() }
            } else {
                chartCanvas()
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                points.forEach { point ->
                    Text(
                        modifier = Modifier.weight(1f),
                        text = point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendDot(incomeColor, "收入")
                LegendDot(expenseColor, "支出")
            }
        }
    }
}

@Composable
private fun DailyExpenseCard(values: List<Long>) {
    val zzz = isZzzTheme
    val expenseColor = if (zzz) ZzzSignalOrange else MaterialTheme.colorScheme.error
    val labelColor = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant
    val total = values.sum()

    ChartCard(title = "当月每日消费") {
        if (values.isEmpty() || total == 0L) {
            EmptyHint("本月暂无支出")
        } else {
            val dailyCanvas: @Composable () -> Unit = {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    if (zzz) {
                        val gridColor = ZzzBorderMuted.copy(alpha = 0.7f)
                        listOf(0.25f, 0.5f, 0.75f).forEach { fraction ->
                            val y = size.height * fraction
                            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                        }
                    }
                    val maxValue = values.maxOf { it }.coerceAtLeast(1L).toFloat()
                    val slot = size.width / values.size
                    val barWidth = slot * 0.6f
                    val corner = CornerRadius(3.dp.toPx())
                    values.forEachIndexed { index, cents ->
                        val barHeight = cents / maxValue * size.height
                        if (barHeight > 0f) {
                            if (zzz) {
                                drawRoundRect(
                                    color = expenseColor,
                                    topLeft = Offset(slot * index + (slot - barWidth) / 2f, size.height - barHeight),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = corner
                                )
                            } else {
                                drawRect(
                                    color = expenseColor,
                                    topLeft = Offset(slot * index + (slot - barWidth) / 2f, size.height - barHeight),
                                    size = Size(barWidth, barHeight)
                                )
                            }
                        }
                    }
                }
            }
            if (zzz) {
                ZzzChartMonitor { dailyCanvas() }
            } else {
                dailyCanvas()
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("1日", "10日", "20日", "${values.size}日").forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor
                    )
                }
            }
            Text(
                text = "合计 " + com.zhanglv.expense.domain.Money.format(total),
                style = MaterialTheme.typography.bodySmall,
                color = labelColor
            )
        }
    }
}

@Composable
private fun ZzzChartMonitor(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ZzzSlotShape)
            .background(ZzzCrtScreen)
            .zzzCrtScanlines()
            .border(1.dp, ZzzBorderMetal, ZzzSlotShape)
            .zzzViewfinderCorners(color = ZzzBorderBright)
            .padding(12.dp)
    ) {
        content()
    }
}

@Composable
private fun CategoryPieCard(categories: List<CategoryStat>) {
    val zzz = isZzzTheme
    val holeColor = if (zzz) ZzzCrtScreen else MaterialTheme.colorScheme.surface
    val palette = if (zzz) {
        ZzzChartPalette
    } else {
        listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.error,
            Color(0xFF7E57C2),
            Color(0xFF26A69A),
            Color(0xFFFFA726),
            Color(0xFF8D6E63)
        )
    }
    val total = categories.sumOf { it.totalCents }

    ChartCard(title = "本月支出分类占比") {
        if (categories.isEmpty() || total == 0L) {
            EmptyHint("本月暂无支出")
        } else {
            val pieBox: @Composable () -> Unit = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(180.dp)) {
                        var startAngle = -90f
                        categories.forEachIndexed { index, stat ->
                            val sweep = stat.totalCents.toFloat() / total.toFloat() * 360f
                            drawArc(
                                color = palette[index % palette.size],
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height)
                            )
                            if (zzz && categories.size > 1) {
                                drawArc(
                                    color = ZzzCrtScreen,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = true,
                                    topLeft = Offset.Zero,
                                    size = Size(size.width, size.height),
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                            }
                            startAngle += sweep
                        }
                        val innerRadius = size.minDimension / 4f
                        drawCircle(color = holeColor, radius = innerRadius)
                        if (zzz) {
                            drawCircle(
                                color = ZzzBorderMetal,
                                radius = innerRadius,
                                style = Stroke(
                                    width = 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                )
                            )
                        }
                    }
                }
            }
            if (zzz) {
                ZzzChartMonitor { pieBox() }
            } else {
                pieBox()
            }
            categories.forEachIndexed { index, stat ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                palette[index % palette.size],
                                if (zzz) RoundedCornerShape(3.dp) else CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        modifier = Modifier.weight(1f),
                        text = stat.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (zzz) ZzzInkWhite else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = String.format(
                            Locale.CHINA,
                            "%s · %d%%",
                            stat.amountText,
                            stat.percent
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
