package com.zhanglv.expense.ui.stats

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryStat
import com.zhanglv.expense.domain.CsvExporter
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.ui.theme.LocalThemePalette
import com.zhanglv.expense.ui.theme.components.AmountText
import com.zhanglv.expense.ui.theme.components.AppScaffold
import com.zhanglv.expense.ui.theme.components.EmptyState
import com.zhanglv.expense.ui.theme.components.HeaderAction
import com.zhanglv.expense.ui.theme.components.MetricCard
import com.zhanglv.expense.ui.theme.components.SurfaceCard
import com.zhanglv.expense.ui.theme.components.ThemeAlertDialog
import com.zhanglv.expense.ui.theme.components.ThemeChip
import com.zhanglv.expense.ui.theme.components.ThemeProgressBar
import com.zhanglv.expense.ui.theme.components.ThemeTextField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun StatsScreen(
    repository: LedgerRepository,
    year: Int,
    month: Int,
    onBack: () -> Unit,
    onOpenCharts: () -> Unit,
    viewModel: StatsViewModel = viewModel(
        key = "stats-$year-$month",
        factory = StatsViewModelFactory(repository, year, month)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showBudgetDialog by remember { mutableStateOf(false) }
    var budgetInput by remember { mutableStateOf("") }
    val palette = LocalThemePalette.current

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var exportMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(exportMessage) {
        exportMessage?.let {
            snackbarHostState.showSnackbar(it)
            exportMessage = null
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                exportMessage = runCatching {
                    withContext(Dispatchers.IO) {
                        val records = repository.queryMonthRecords(year, month)
                        val csv = CsvExporter.build(records)
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(csv.toByteArray(Charsets.UTF_8))
                        } ?: throw IllegalStateException("无法写入所选文件")
                    }
                    "已导出 ${year}年${month}月 明细"
                }.getOrElse { it.message ?: "导出失败" }
            }
        }
    }

    AppScaffold(
        title = "统计",
        onBack = onBack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        actions = {
            HeaderAction(text = "图表") { onOpenCharts() }
            HeaderAction(text = "导出") {
                exportLauncher.launch(
                    String.format(Locale.US, "zhanglv-%d-%02d.csv", year, month)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    text = "${state.year}年${state.month}月",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onSurface
                )
            }
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThemeChip(
                        text = "支出",
                        selected = state.type == TxType.EXPENSE,
                        onClick = { viewModel.setType(TxType.EXPENSE) }
                    )
                    ThemeChip(
                        text = "收入",
                        selected = state.type == TxType.INCOME,
                        onClick = { viewModel.setType(TxType.INCOME) }
                    )
                }
            }
            item {
                MetricCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    label = if (state.type == TxType.EXPENSE) "本月支出" else "本月收入",
                    value = state.totalText,
                    valueColor = if (state.type == TxType.EXPENSE) palette.error else palette.primary,
                    footnote = "共 ${state.totalCount} 笔"
                )
            }
            item {
                BudgetCard(
                    state = state,
                    onEdit = {
                        budgetInput = state.budgetText
                        showBudgetDialog = true
                    },
                    onClear = viewModel::clearBudget
                )
            }
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        label = "本月结余",
                        value = state.balanceText
                    )
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        label = "日均支出",
                        value = state.dailyAverageText
                    )
                }
            }
            if (state.error != null) {
                item {
                    Text(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        text = state.error.orEmpty(),
                        color = palette.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if (state.items.isEmpty()) {
                item {
                    EmptyState(
                        text = if (state.type == TxType.EXPENSE) "本月暂无支出记录" else "本月暂无收入记录"
                    )
                }
            } else {
                items(state.items, key = { it.name }) { stat ->
                    CategoryStatRow(stat = stat, expense = state.type == TxType.EXPENSE)
                    HorizontalDivider(color = palette.outlineVariant)
                }
            }
        }
    }

    if (showBudgetDialog) {
        ThemeAlertDialog(
            title = if (state.budgetSet) "修改本月预算" else "设置本月预算",
            text = "留空并保存可清除预算。",
            confirmLabel = "保存",
            onConfirm = {
                showBudgetDialog = false
                viewModel.setBudget(budgetInput)
            },
            onDismiss = { showBudgetDialog = false },
            extra = {
                ThemeTextField(
                    value = budgetInput,
                    onValueChange = { budgetInput = it },
                    label = "预算金额（元）",
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Decimal
                )
            }
        )
    }
}

@Composable
private fun BudgetCard(
    state: StatsUiState,
    onEdit: () -> Unit,
    onClear: () -> Unit
) {
    val palette = LocalThemePalette.current
    SurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.type == TxType.EXPENSE) "本月支出预算" else "本月收入目标",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onSurfaceVariant
                )
                AmountText(
                    text = if (state.budgetSet) state.budgetText else "未设置",
                    color = if (state.budgetOver) palette.error else palette.onSurface
                )
            }
            if (state.budgetSet) {
                ThemeProgressBar(
                    progress = state.budgetPercent.coerceAtMost(100) / 100f,
                    color = if (state.budgetOver) palette.error else palette.primary
                )
            }
            Text(
                text = state.budgetHint,
                style = MaterialTheme.typography.bodySmall,
                color = if (state.budgetOver) palette.error else palette.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEdit) {
                    Text(
                        text = if (state.budgetSet) "修改预算" else "设置预算",
                        color = palette.primary
                    )
                }
                if (state.budgetSet) {
                    TextButton(onClick = onClear) {
                        Text(text = "清除预算", color = palette.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryStatRow(stat: CategoryStat, expense: Boolean) {
    val palette = LocalThemePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stat.name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.onSurface
            )
            AmountText(
                text = stat.amountText,
                color = if (expense) palette.error else palette.primary
            )
        }
        ThemeProgressBar(
            progress = stat.percent / 100f,
            color = if (expense) palette.error else palette.primary
        )
        Text(
            text = "占比 ${stat.percent}% · ${stat.count} 笔",
            style = MaterialTheme.typography.labelSmall,
            color = palette.onSurfaceVariant
        )
    }
}
