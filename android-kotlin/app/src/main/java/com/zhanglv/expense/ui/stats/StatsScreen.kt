package com.zhanglv.expense.ui.stats

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzAlertRed
import com.zhanglv.expense.ui.home.ZzzBorderHard
import com.zhanglv.expense.ui.home.ZzzBorderMuted
import com.zhanglv.expense.ui.home.ZzzCategoryBadge
import com.zhanglv.expense.ui.home.ZzzInkMuted
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.ZzzPillShape
import com.zhanglv.expense.ui.home.ZzzSignalOrange
import com.zhanglv.expense.ui.home.ZzzSlotShape
import com.zhanglv.expense.ui.home.ZzzSurface
import com.zhanglv.expense.ui.home.rememberZzzStripePhase
import com.zhanglv.expense.ui.home.zzzHazardBar
import com.zhanglv.expense.ui.home.zzzWallpaper
import com.zhanglv.expense.ui.theme.LedgerButton
import com.zhanglv.expense.ui.theme.LedgerChip
import com.zhanglv.expense.ui.theme.LedgerDialog
import com.zhanglv.expense.ui.theme.LedgerOutlineButton
import com.zhanglv.expense.ui.theme.LedgerPanel
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.LedgerTopBar
import com.zhanglv.expense.ui.theme.ZzzBangbooMascot
import com.zhanglv.expense.ui.theme.ZzzBangbooMood
import com.zhanglv.expense.ui.theme.ZzzEmptyState
import com.zhanglv.expense.ui.theme.ZzzItalicDisplayStyle
import com.zhanglv.expense.ui.theme.ZzzMonoTagStyle
import com.zhanglv.expense.ui.theme.ZzzProgressBar
import com.zhanglv.expense.ui.theme.ZzzSegmentedRail
import com.zhanglv.expense.ui.theme.ZzzTopBarActionChip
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
                subtitle = "HDD // STATS",
                onBack = onBack,
                actions = {
                    if (isZzzTheme) {
                        ZzzTopBarActionChip(text = "图表", onClick = onOpenCharts, accent = true)
                        ZzzTopBarActionChip(
                            text = "导出",
                            onClick = {
                                exportLauncher.launch(
                                    String.format(Locale.US, "zhanglv-%d-%02d.csv", year, month)
                                )
                            }
                        )
                    } else {
                        TextButton(onClick = onOpenCharts) { Text("图表") }
                        TextButton(
                            onClick = {
                                exportLauncher.launch(
                                    String.format(Locale.US, "zhanglv-%d-%02d.csv", year, month)
                                )
                            }
                        ) { Text("导出") }
                    }
                }
            )
        }
    ) { innerPadding ->
        val zzz = isZzzTheme
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(if (zzz) Modifier.zzzWallpaper() else Modifier)
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                if (zzz) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            Modifier
                                .width(4.dp)
                                .height(16.dp)
                                .background(ZzzAcidGreen, RoundedCornerShape(2.dp))
                        )
                        Text(
                            text = "${state.year}年${state.month}月",
                            style = ZzzItalicDisplayStyle.copy(fontSize = 17.sp, fontFeatureSettings = "tnum"),
                            color = ZzzInkWhite
                        )
                    }
                } else {
                    Text(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        text = "${state.year}年${state.month}月",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            item {
                if (zzz) {
                    ZzzSegmentedRail(
                        options = listOf(
                            TxType.EXPENSE to "支出",
                            TxType.INCOME to "收入"
                        ),
                        selected = state.type,
                        onSelect = viewModel::setType,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                } else {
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
                    val emptyMsg = if (state.type == TxType.EXPENSE) "本月暂无支出记录" else "本月暂无收入记录"
                    if (zzz) {
                        ZzzEmptyState(
                            text = emptyMsg,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    } else {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            text = emptyMsg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(state.items, key = { it.name }) { stat ->
                    CategoryStatRow(stat = stat, expense = state.type == TxType.EXPENSE)
                    if (!zzz) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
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
                    ZzzItalicDisplayStyle.copy(fontSize = 36.sp, fontFeatureSettings = "tnum")
                } else {
                    MaterialTheme.typography.titleLarge
                },
                color = when {
                    isZzzTheme && state.type == TxType.EXPENSE -> ZzzSignalOrange
                    isZzzTheme -> ZzzAcidGreen
                    state.type == TxType.EXPENSE -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.primary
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
                    style = if (isZzzTheme) {
                        ZzzItalicDisplayStyle.copy(fontSize = 18.sp, fontFeatureSettings = "tnum")
                    } else {
                        MaterialTheme.typography.bodyLarge
                    },
                    color = when {
                        state.budgetOver && isZzzTheme -> ZzzAlertRed
                        state.budgetOver -> MaterialTheme.colorScheme.error
                        isZzzTheme -> ZzzInkWhite
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
            if (state.budgetSet) {
                val progress = (if (state.budgetPercent > 100) 100 else state.budgetPercent) / 100f
                if (isZzzTheme) {
                    if (state.budgetOver) {
                        val hazardPhase = rememberZzzStripePhase(2200)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(ZzzPillShape)
                                .zzzHazardBar(
                                    primary = ZzzSignalOrange,
                                    secondary = ZzzBorderHard,
                                    stripeWidth = 8.dp,
                                    phase = hazardPhase
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(ZzzPillShape)
                                    .background(ZzzBorderHard)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "OVER BUDGET // 已超支",
                                    style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                                    color = ZzzSignalOrange
                                )
                            }
                        }
                    }
                    ZzzProgressBar(
                        progress = progress,
                        over = state.budgetOver,
                        modifier = Modifier.fillMaxWidth(),
                        height = 12.dp
                    )
                } else {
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
            }
            if (isZzzTheme) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ZzzBangbooMascot(
                        modifier = Modifier.size(32.dp),
                        mood = if (state.budgetOver) ZzzBangbooMood.WORRIED else ZzzBangbooMood.HAPPY,
                        showBody = true
                    )
                    Text(
                        text = state.budgetHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.budgetOver) ZzzAlertRed else ZzzInkMuted,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Text(
                    text = state.budgetHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (state.budgetOver) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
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
    val zzz = isZzzTheme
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
                color = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = if (zzz) {
                    ZzzItalicDisplayStyle.copy(fontSize = 20.sp, fontFeatureSettings = "tnum")
                } else {
                    MaterialTheme.typography.titleMedium
                },
                color = if (zzz) ZzzInkWhite else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CategoryStatRow(stat: CategoryStat, expense: Boolean) {
    val zzz = isZzzTheme
    val amountColor = when {
        zzz && expense -> ZzzSignalOrange
        zzz -> ZzzAcidGreen
        expense -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }
    Column(
        modifier = if (zzz) {
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(ZzzSlotShape)
                .background(ZzzSurface)
                .border(1.dp, ZzzBorderMuted, ZzzSlotShape)
                .padding(14.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        },
        verticalArrangement = Arrangement.spacedBy(if (zzz) 8.dp else 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (zzz) 10.dp else 0.dp)
        ) {
            if (zzz) ZzzCategoryBadge(stat.name, !expense)
            Text(
                modifier = Modifier.weight(1f),
                text = stat.name,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (zzz) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (zzz) ZzzInkWhite else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stat.amountText,
                style = if (zzz) {
                    ZzzItalicDisplayStyle.copy(fontSize = 17.sp, fontFeatureSettings = "tnum")
                } else {
                    MaterialTheme.typography.bodyLarge
                },
                color = amountColor
            )
        }
        if (zzz) {
            ZzzProgressBar(
                progress = stat.percent / 100f,
                over = expense,
                modifier = Modifier.fillMaxWidth(),
                height = 8.dp
            )
        } else {
            LinearProgressIndicator(
                progress = { stat.percent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            )
        }
        Text(
            text = "占比 ${stat.percent}% · ${stat.count} 笔",
            style = MaterialTheme.typography.labelSmall,
            color = if (zzz) ZzzInkMuted else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
