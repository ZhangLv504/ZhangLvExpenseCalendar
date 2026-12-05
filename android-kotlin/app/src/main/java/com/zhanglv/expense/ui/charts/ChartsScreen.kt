package com.zhanglv.expense.ui.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryStat
import com.zhanglv.expense.domain.MonthPoint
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
            TopAppBar(
                title = { Text("图表") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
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
    Card(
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
            Text(text = title, style = MaterialTheme.typography.titleSmall)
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
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TrendCard(points: List<MonthPoint>) {
    val incomeColor = MaterialTheme.colorScheme.primary
    val expenseColor = MaterialTheme.colorScheme.error
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    ChartCard(title = "近 ${points.size} 个月收支") {
        if (points.isEmpty() || points.all { it.incomeCents == 0L && it.expenseCents == 0L }) {
            EmptyHint("暂无数据")
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                val maxValue = maxOf(
                    points.maxOf { it.incomeCents },
                    points.maxOf { it.expenseCents }
                ).coerceAtLeast(1L).toFloat()
                val groupWidth = size.width / points.size
                val barWidth = groupWidth * 0.26f
                val gap = 2.dp.toPx()
                points.forEachIndexed { index, point ->
                    val centerX = groupWidth * index + groupWidth / 2f
                    val incomeHeight = point.incomeCents / maxValue * size.height
                    val expenseHeight = point.expenseCents / maxValue * size.height
                    if (incomeHeight > 0f) {
                        drawRect(
                            color = incomeColor,
                            topLeft = Offset(centerX - barWidth - gap, size.height - incomeHeight),
                            size = Size(barWidth, incomeHeight)
                        )
                    }
                    if (expenseHeight > 0f) {
                        drawRect(
                            color = expenseColor,
                            topLeft = Offset(centerX + gap, size.height - expenseHeight),
                            size = Size(barWidth, expenseHeight)
                        )
                    }
                }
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
    val expenseColor = MaterialTheme.colorScheme.error
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val total = values.sum()

    ChartCard(title = "当月每日消费") {
        if (values.isEmpty() || total == 0L) {
            EmptyHint("本月暂无支出")
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val maxValue = values.maxOf { it }.coerceAtLeast(1L).toFloat()
                val slot = size.width / values.size
                val barWidth = slot * 0.6f
                values.forEachIndexed { index, cents ->
                    val barHeight = cents / maxValue * size.height
                    if (barHeight > 0f) {
                        drawRect(
                            color = expenseColor,
                            topLeft = Offset(slot * index + (slot - barWidth) / 2f, size.height - barHeight),
                            size = Size(barWidth, barHeight)
                        )
                    }
                }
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
private fun CategoryPieCard(categories: List<CategoryStat>) {
    val surface = MaterialTheme.colorScheme.surface
    val palette = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.error,
        Color(0xFF7E57C2),
        Color(0xFF26A69A),
        Color(0xFFFFA726),
        Color(0xFF8D6E63)
    )
    val total = categories.sumOf { it.totalCents }

    ChartCard(title = "本月支出分类占比") {
        if (categories.isEmpty() || total == 0L) {
            EmptyHint("本月暂无支出")
        } else {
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
                        startAngle += sweep
                    }
                    drawCircle(color = surface, radius = size.minDimension / 4f)
                }
            }
            categories.forEachIndexed { index, stat ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(palette[index % palette.size], CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        modifier = Modifier.weight(1f),
                        text = stat.name,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = String.format(
                            Locale.CHINA,
                            "%s · %d%%",
                            stat.amountText,
                            stat.percent
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
