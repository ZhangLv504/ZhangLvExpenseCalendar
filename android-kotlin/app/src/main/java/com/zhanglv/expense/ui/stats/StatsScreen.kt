package com.zhanglv.expense.ui.stats

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryStat
import com.zhanglv.expense.domain.CsvExporter
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.ui.home.ZzzCategoryBadge
import com.zhanglv.expense.ui.theme.LedgerButton
import com.zhanglv.expense.ui.theme.LedgerChip
import com.zhanglv.expense.ui.theme.LedgerDialog
import com.zhanglv.expense.ui.theme.LedgerOutlineButton
import com.zhanglv.expense.ui.theme.LedgerPanel
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.LedgerTopBar
import com.zhanglv.expense.ui.theme.ZzzDisplayStyle
import com.zhanglv.expense.ui.theme.isZzzTheme
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LedgerTopBar(
                title = "统计",
                onBack = onBack,
                actions = {
                    TextButton(onClick = onOpenCharts) { Text("图表") }
                    TextButton(
                        onClick = {
                            exportLauncher.launch(
                                String.format(Locale.US, "zhanglv-%d-%02d.csv", year, month)
                            )
                        }
                    ) { Text("导出") }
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
            item {
                Text(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    text = "${state.year}年${state.month}月",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LedgerChip(
                        selected = state.type == TxType.EXPENSE,
                        onClick = { viewModel.setType(TxType.EXPENSE) },
                        label = { Text("支出") }
                    )
                    LedgerChip(
                        selected = state.type == TxType.INCOME,
                        onClick = { viewModel.setType(TxType.INCOME) },
                        label = { Text("收入") }
                    )
                }
            }
            item {
                TotalCard(state = state)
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
                BalanceRow(balanceText = state.balanceText, dailyAverageText = state.dailyAverageText)
            }
            if (state.error != null) {
                item {
                    Text(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        text = state.error.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if (state.items.isEmpty()) {
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        text = if (state.type == TxType.EXPENSE) "本月暂无支出记录" else "本月暂无收入记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(state.items, key = { it.name }) { stat ->
                    CategoryStatRow(stat = stat, expense = state.type == TxType.EXPENSE)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }

    if (showBudgetDialog) {
        LedgerDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = if (state.budgetSet) "修改本月预算" else "设置本月预算",
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LedgerTextField(
                        value = budgetInput,
                        onValueChange = { budgetInput = it },
                        label = "预算金额（元）",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Text(
                        text = "留空并保存可清除预算",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                LedgerButton(
                    onClick = {
                        showBudgetDialog = false
                        viewModel.setBudget(budgetInput)
                    }
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun TotalCard(state: StatsUiState) {
    LedgerPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            LedgerSectionLabel(
                text = if (state.type == TxType.EXPENSE) "本月支出" else "本月收入",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = state.totalText,
                style = if (isZzzTheme) {
                    ZzzDisplayStyle.copy(fontSize = 34.sp)
                } else {
                    MaterialTheme.typography.titleLarge
                },
                color = if (state.type == TxType.EXPENSE) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
            Text(
                text = "共 ${state.totalCount} 笔",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BudgetCard(
    state: StatsUiState,
    onEdit: () -> Unit,
    onClear: () -> Unit
) {
    LedgerPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LedgerSectionLabel(
                    modifier = Modifier.weight(1f),
                    text = if (state.type == TxType.EXPENSE) "本月支出预算" else "本月收入目标",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (state.budgetSet) state.budgetText else "未设置",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (state.budgetOver) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
            if (state.budgetSet) {
                val progress = (if (state.budgetPercent > 100) 100 else state.budgetPercent) / 100f
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = if (state.budgetOver) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
            Text(
                text = state.budgetHint,
                style = MaterialTheme.typography.bodySmall,
                color = if (state.budgetOver) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LedgerOutlineButton(onClick = onEdit) { Text(if (state.budgetSet) "修改预算" else "设置预算") }
                if (state.budgetSet) {
                    TextButton(onClick = onClear) { Text("清除预算") }
                }
            }
        }
    }
}

@Composable
private fun BalanceRow(balanceText: String, dailyAverageText: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SmallMetricCard(
            modifier = Modifier.weight(1f),
            label = "本月结余",
            value = balanceText
        )
        SmallMetricCard(
            modifier = Modifier.weight(1f),
            label = "日均支出",
            value = dailyAverageText
        )
    }
}

@Composable
private fun SmallMetricCard(modifier: Modifier = Modifier, label: String, value: String) {
    LedgerPanel(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun CategoryStatRow(stat: CategoryStat, expense: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isZzzTheme) 10.dp else 0.dp)
        ) {
            if (isZzzTheme) ZzzCategoryBadge(stat.name, !expense)
            Text(
                modifier = Modifier.weight(1f),
                text = stat.name,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stat.amountText,
                style = MaterialTheme.typography.bodyLarge,
                color = if (expense) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
        LinearProgressIndicator(
            progress = { stat.percent / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        )
        Text(
            text = "占比 ${stat.percent}% · ${stat.count} 笔",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
