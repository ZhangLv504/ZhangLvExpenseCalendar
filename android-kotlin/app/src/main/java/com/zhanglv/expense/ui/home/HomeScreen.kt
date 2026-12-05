package com.zhanglv.expense.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.R
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.TransactionRecord
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.ui.theme.AppThemeStyle
import com.zhanglv.expense.ui.theme.LedgerChip
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.LocalAppThemeStyle
import com.zhanglv.expense.ui.theme.ZzzCircleIconButton
import com.zhanglv.expense.ui.theme.ZzzDisplayStyle
import com.zhanglv.expense.ui.theme.ZzzItalicDisplayStyle
import com.zhanglv.expense.ui.theme.ZzzMonoTagStyle
import com.zhanglv.expense.ui.theme.ZzzMonthPill
import com.zhanglv.expense.ui.theme.ZzzPressButton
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
    val zzz = LocalAppThemeStyle.current == AppThemeStyle.ZENLESS
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val canGoNext by viewModel.canGoNextMonth.collectAsStateWithLifecycle()
    val searchText by viewModel.searchKeyword.collectAsStateWithLifecycle()
    val filterType by viewModel.filterType.collectAsStateWithLifecycle()
    val homeListState = rememberLazyListState()
    val ledgerListState = rememberLazyListState()
    var showLedger by rememberSaveable { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = showLedger) { showLedger = false }

    Scaffold(
        topBar = { HomeHeader(onManageCategories, onOpenBackup, onOpenTheme) },
        bottomBar = {
            HomeNavigation(
                showLedger = showLedger,
                onHome = { showLedger = false },
                onLedger = { showLedger = true },
                onCalendar = { onOpenCalendar(state.year, state.month) },
                onStats = { onOpenStats(state.year, state.month) }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (zzz) Modifier.background(ZzzBgDeep).zzzDotMatrix() else Modifier)
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = if (showLedger) ledgerListState else homeListState,
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().fillMaxHeight(),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showLedger) {
                    item(key = "ledger-month") {
                        if (zzz) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ZzzMonthPill(
                                    text = "${state.year}年${state.month}月",
                                    canGoNext = canGoNext,
                                    onPrevious = viewModel::previousMonth,
                                    onNext = viewModel::nextMonth
                                )
                            }
                        } else {
                            MonthPicker(
                                text = "${state.year}年${state.month}月",
                                canGoNext = canGoNext,
                                onPrevious = viewModel::previousMonth,
                                onNext = viewModel::nextMonth,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else if (zzz) {
                    item(key = "month-overview") {
                        ZzzMonthOverview(
                            state = state,
                            canGoNext = canGoNext,
                            onPrevious = viewModel::previousMonth,
                            onNext = viewModel::nextMonth,
                            onAddRecord = onAddRecord
                        )
                    }
                } else {
                    item(key = "month-overview") {
                        MonthOverview(
                            state = state,
                            canGoNext = canGoNext,
                            onPrevious = viewModel::previousMonth,
                            onNext = viewModel::nextMonth,
                            onAddRecord = onAddRecord
                        )
                    }
                }
                item(key = "records-header") {
                    RecordListHeader(
                        showFilters = showFilters,
                        filterActive = state.filterActive,
                        onToggleFilters = { showFilters = !showFilters },
                        searchText = searchText,
                        onSearchChange = viewModel::setSearchKeyword,
                        filterType = filterType,
                        onFilter = viewModel::setFilterType
                    )
                }
                if (state.days.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            text = if (state.monthEmpty) {
                                if (showLedger) "本月暂无账目" else "本月暂无账目，点击「记一笔」开始记录"
                            } else {
                                "没有符合条件的账目"
                            },
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                state.days.forEach { day ->
                    item(key = "day-${day.date}") { DayHeader(day) }
                    items(day.records, key = { "tx-${it.id}" }) { record ->
                        RecordRow(record, onClick = { onEditRecord(record.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    onManageCategories: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenTheme: () -> Unit
) {
    val theme = LocalAppThemeStyle.current
    val zzz = theme == AppThemeStyle.ZENLESS
    var menuExpanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().background(theme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (zzz) {
                Row(
                    modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .background(ZzzSignalOrange, CircleShape)
                            .border(2.dp, ZzzBorderHard, CircleShape)
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = ZzzItalicDisplayStyle.copy(fontSize = 25.sp),
                        color = ZzzInkWhite
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ZzzAcidGreen)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ZZZ",
                            style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                            color = ZzzBorderHard
                        )
                    }
                }
            } else {
                Text(
                    stringResource(R.string.app_name),
                    modifier = Modifier.weight(1f),
                    style = homeTitleStyle(theme),
                    color = theme.text
                )
            }
            Box {
                if (zzz) {
                    ZzzCircleIconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "更多",
                            tint = ZzzInkWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "更多", tint = theme.text)
                    }
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = if (zzz) ZzzSurfaceHigh else MaterialTheme.colorScheme.surfaceContainer
                ) {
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
                    DropdownMenuItem(
                        text = { Text("主题风格") },
                        onClick = {
                            menuExpanded = false
                            onOpenTheme()
                        }
                    )
                }
            }
        }
        if (theme == AppThemeStyle.ARKNIGHTS) {
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = theme.outline)
        }
    }
}

@Composable
private fun RecordListHeader(
    showFilters: Boolean,
    filterActive: Boolean,
    onToggleFilters: () -> Unit,
    searchText: String,
    onSearchChange: (String) -> Unit,
    filterType: Int,
    onFilter: (Int) -> Unit
) {
    val theme = LocalAppThemeStyle.current
    val zzz = theme == AppThemeStyle.ZENLESS
    val shape = MaterialTheme.shapes.small
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (zzz) {
                    LedgerSectionLabel("最近流水")
                } else {
                    val titlePlate = if (theme == AppThemeStyle.GENSHIN) {
                        Modifier.background(theme.surface, shape)
                    } else {
                        Modifier
                    }
                    Text(
                        "最近流水",
                        modifier = titlePlate.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = homeTitleStyle(theme, section = true),
                        color = theme.text
                    )
                }
            }
            if (zzz) {
                ZzzCircleIconButton(
                    onClick = onToggleFilters,
                    highlighted = filterActive || showFilters
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = when {
                            showFilters -> "收起搜索与筛选"
                            filterActive -> "搜索与筛选，已筛选"
                            else -> "搜索与筛选"
                        },
                        tint = if (filterActive) ZzzAcidGreen else ZzzInkWhite,
                        modifier = Modifier.size(19.dp)
                    )
                }
            } else {
                IconButton(onClick = onToggleFilters) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = when {
                            showFilters -> "收起搜索与筛选"
                            filterActive -> "搜索与筛选，已筛选"
                            else -> "搜索与筛选"
                        },
                        tint = if (filterActive) theme.selection else theme.text
                    )
                }
            }
        }
        if (showFilters) {
            if (zzz) {
                LedgerTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = searchText,
                    onValueChange = onSearchChange,
                    label = "搜索分类或备注",
                    singleLine = true,
                    trailingIcon = if (searchText.isNotEmpty()) {
                        {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "清空搜索", tint = ZzzInkMuted)
                            }
                        }
                    } else {
                        null
                    }
                )
            } else {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = searchText,
                    onValueChange = onSearchChange,
                    label = { Text("搜索分类或备注") },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "清空搜索")
                            }
                        }
                    },
                    shape = shape,
                    singleLine = true
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    HomeViewModel.TYPE_ALL to "全部",
                    TxType.EXPENSE.code to "支出",
                    TxType.INCOME.code to "收入"
                ).forEach { (code, label) ->
                    if (zzz) {
                        LedgerChip(
                            selected = filterType == code,
                            onClick = { onFilter(code) },
                            label = { Text(label) }
                        )
                    } else {
                        FilterChip(
                            selected = filterType == code,
                            onClick = { onFilter(code) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayHeader(day: DayGroup) {
    val zzz = LocalAppThemeStyle.current == AppThemeStyle.ZENLESS
    val colors = MaterialTheme.colorScheme
    val weekday = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINA)
    val totals = buildList {
        if (day.incomeCents > 0) add("收 ${day.incomeText.asYuan()}")
        if (day.expenseCents > 0) add("支 ${day.expenseText.asYuan()}")
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = if (zzz) 4.dp else 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (zzz) {
            Box(
                Modifier
                    .width(3.dp)
                    .height(12.dp)
                    .background(ZzzSignalOrange, RoundedCornerShape(2.dp))
            )
        }
        Text(
            "${day.date.monthValue}月${day.date.dayOfMonth}日 $weekday",
            modifier = Modifier.weight(1f),
            style = if (zzz) {
                ZzzDisplayStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.labelLarge
            },
            color = if (zzz) ZzzInkWhite else colors.onSurfaceVariant
        )
        Text(
            totals.joinToString("  "),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            style = if (zzz) {
                ZzzMonoTagStyle.copy(fontSize = 12.sp)
            } else {
                MaterialTheme.typography.labelMedium
            },
            color = if (zzz) ZzzInkMuted else colors.onSurfaceVariant
        )
    }
}

@Composable
private fun RecordRow(record: TransactionRecord, onClick: () -> Unit) {
    val theme = LocalAppThemeStyle.current
    val zzz = theme == AppThemeStyle.ZENLESS
    val shape = if (zzz) ZzzSlotShape else MaterialTheme.shapes.small
    val income = record.type == TxType.INCOME
    val timeline = theme == AppThemeStyle.WUTHERING
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (zzz) ZzzSurface else theme.surface)
            .then(
                if (zzz) Modifier.border(1.dp, ZzzBorderMuted, shape) else Modifier
            )
            .clickable(onClick = onClick)
            .heightIn(min = 58.dp)
            .drawBehind {
                if (timeline) {
                    val x = 9.dp.toPx()
                    drawLine(theme.selection.copy(alpha = 0.34f), Offset(x, 0f), Offset(x, size.height))
                    drawCircle(theme.selection, 2.5.dp.toPx(), Offset(x, size.height / 2))
                }
            }
            .padding(
                start = if (timeline) 20.dp else 12.dp,
                end = 12.dp,
                top = 10.dp,
                bottom = 10.dp
            ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (zzz) {
            ZzzCategoryBadge(record.categoryName, income)
        } else {
            val marker = if (income) theme.selection else theme.mutedText
            Box(
                modifier = Modifier.size(32.dp).background(marker.copy(alpha = 0.14f), shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (income) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                    tint = marker
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                record.categoryName,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (zzz) FontWeight.Bold else FontWeight.Normal
                ),
                color = theme.text
            )
            if (record.note.isNotBlank()) {
                Text(
                    record.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            record.signedAmountText.asYuan(),
            modifier = Modifier.weight(0.9f),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = when {
                zzz && income -> ZzzAcidGreen
                zzz -> ZzzInkWhite
                income -> theme.selection
                else -> theme.text
            },
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun HomeNavigation(
    showLedger: Boolean,
    onHome: () -> Unit,
    onLedger: () -> Unit,
    onCalendar: () -> Unit,
    onStats: () -> Unit
) {
    val theme = LocalAppThemeStyle.current
    val zzz = theme == AppThemeStyle.ZENLESS
    if (zzz) {
        Column(Modifier.fillMaxWidth().background(ZzzBgDeep)) {
            HorizontalDivider(color = ZzzBorderMetal, thickness = 1.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ZzzSurface)
                        .border(1.dp, ZzzBorderMuted, RoundedCornerShape(20.dp))
                        .selectableGroup()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LedgerTab(Modifier.weight(1f), "首页", !showLedger, ZzzInkMuted, ZzzAcidGreen, ZzzBorderHard, onHome) {
                        Icon(Icons.Default.Home, contentDescription = null)
                    }
                    LedgerTab(Modifier.weight(1f), "账单", showLedger, ZzzInkMuted, ZzzAcidGreen, ZzzBorderHard, onLedger) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                    }
                    LedgerTab(Modifier.weight(1f), "统计", false, ZzzInkMuted, ZzzAcidGreen, ZzzBorderHard, onStats) { tint ->
                        StatsBarIcon(tint)
                    }
                    LedgerTab(Modifier.weight(1f), "日历", false, ZzzInkMuted, ZzzAcidGreen, ZzzBorderHard, onCalendar) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                    }
                }
            }
        }
        return
    }

    Column(Modifier.background(theme.surface)) {
        HorizontalDivider(color = theme.outline.copy(alpha = 0.5f))
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                .selectableGroup().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Top
        ) {
            LedgerTab(Modifier.weight(1f), "首页", !showLedger, theme.mutedText, theme.selection, theme.background, onHome) {
                Icon(Icons.Default.Home, contentDescription = null)
            }
            LedgerTab(Modifier.weight(1f), "账单", showLedger, theme.mutedText, theme.selection, theme.background, onLedger) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
            }
            LedgerTab(Modifier.weight(1f), "统计", false, theme.mutedText, theme.selection, theme.background, onStats) { tint ->
                StatsBarIcon(tint)
            }
            LedgerTab(Modifier.weight(1f), "日历", false, theme.mutedText, theme.selection, theme.background, onCalendar) {
                Icon(Icons.Default.DateRange, contentDescription = null)
            }
        }
    }
}

@Composable
private fun StatsBarIcon(tint: Color) {
    Canvas(Modifier.size(24.dp)) {
        for (index in 0..2) {
            val height = 0.34f + index * 0.22f
            val x = size.width * (0.23f + index * 0.27f)
            drawLine(
                tint, Offset(x, size.height * 0.85f),
                Offset(x, size.height * (0.85f - height)),
                strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun LedgerTab(
    modifier: Modifier,
    label: String,
    selected: Boolean,
    defaultColor: Color,
    selectedBackground: Color,
    selectedForeground: Color,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit
) {
    val zzz = LocalAppThemeStyle.current == AppThemeStyle.ZENLESS
    val shape = if (zzz) ZzzPillShape else MaterialTheme.shapes.small
    val tint = if (selected) selectedForeground else defaultColor
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) selectedBackground else Color.Transparent, shape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = if (zzz) 48.dp else 53.dp)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides tint) {
            icon(tint)
        }
        Text(
            label,
            style = when {
                zzz && selected -> ZzzItalicDisplayStyle.copy(fontSize = 12.sp)
                zzz -> ZzzDisplayStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold)
                else -> MaterialTheme.typography.labelMedium
            },
            color = tint,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ZzzMonthOverview(
    state: HomeUiState,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onAddRecord: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ZzzAssetCard(
            state = state,
            canGoNext = canGoNext,
            onPrevious = onPrevious,
            onNext = onNext
        )
        ZzzAddRecordButton(onClick = onAddRecord)
    }
}

@Composable
private fun ZzzAssetCard(
    state: HomeUiState,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val balance = state.balanceText.asYuan()
    val balanceNegative = state.balanceText.startsWith("-")
    val amountSize = when {
        balance.length > 18 -> 26.sp
        balance.length > 12 -> 34.sp
        else -> 44.sp
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ZzzPanelShape)
            .background(ZzzSurface)
            .zzzHardwareBorder(ZzzPanelShape)
    ) {
        // 顶栏状态条：左“本月结余” + 右内嵌月份胶囊
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ZzzSurfaceHigh)
                .zzzDiagonalStripes(
                    stripeColor = Color.White.copy(alpha = 0.045f),
                    spacing = 10.dp,
                    strokeWidth = 3.dp
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(ZzzSignalOrange, CircleShape)
                )
                Text(
                    text = "本月结余",
                    style = ZzzItalicDisplayStyle.copy(fontSize = 15.sp),
                    color = ZzzInkWhite
                )
            }
            ZzzMonthPill(
                text = "${state.year}年${state.month}月",
                canGoNext = canGoNext,
                onPrevious = onPrevious,
                onNext = onNext
            )
        }

        HorizontalDivider(color = ZzzBorderMuted, thickness = 1.dp)

        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 主结余内凹屏幕槽
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ZzzSlotShape)
                    .background(ZzzRecessed)
                    .border(1.dp, ZzzBorderMuted, ZzzSlotShape)
                    .zzzDotMatrix(dotColor = Color.White.copy(alpha = 0.035f), step = 10.dp)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier
                        .width(4.dp)
                        .height(42.dp)
                        .background(
                            if (balanceNegative) ZzzSignalOrange else ZzzAcidGreen,
                            RoundedCornerShape(2.dp)
                        )
                )
                Text(
                    text = balance,
                    modifier = Modifier.weight(1f),
                    style = ZzzItalicDisplayStyle.copy(
                        fontSize = amountSize,
                        letterSpacing = (-0.5).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (balanceNegative) ZzzSignalOrange else ZzzInkWhite,
                    maxLines = 1
                )
            }

            // 底部收支双舱
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZzzSummaryCabin(
                    label = "收入",
                    value = state.incomeText.asYuan(),
                    dotColor = ZzzAcidGreen,
                    valueColor = ZzzAcidGreen,
                    modifier = Modifier.weight(1f)
                )
                ZzzSummaryCabin(
                    label = "支出",
                    value = state.expenseText.asYuan(),
                    dotColor = ZzzSignalOrange,
                    valueColor = ZzzInkWhite,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ZzzSummaryCabin(
    label: String,
    value: String,
    dotColor: Color,
    valueColor: Color,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .clip(ZzzSlotShape)
            .background(ZzzRecessed)
            .border(1.dp, ZzzBorderMuted, ZzzSlotShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(Modifier.size(6.dp).background(dotColor, CircleShape))
            Text(
                text = label,
                style = ZzzDisplayStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                color = ZzzInkMuted
            )
        }
        Text(
            text = value,
            style = ZzzItalicDisplayStyle.copy(fontSize = 19.sp, fontFeatureSettings = "tnum"),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ZzzAddRecordButton(onClick: () -> Unit) {
    ZzzPressButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        minHeight = 58.dp,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(22.dp))
        Text(
            text = "记一笔",
            style = ZzzItalicDisplayStyle.copy(fontSize = 21.sp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun ZzzCategoryBadge(categoryName: String, income: Boolean) {
    val label = categoryName.trim()
    val category = ZzzCategoryIcon.entries.firstOrNull { label in it.aliases }
        ?: if (income) ZzzCategoryIcon.WALLET else ZzzCategoryIcon.RECEIPT
    val shape = RoundedCornerShape(12.dp)
    val border = if (income) ZzzAcidGreen.copy(alpha = 0.75f) else ZzzBorderMetal
    val iconTint = if (income) ZzzAcidGreen else ZzzInkWhite

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(shape)
            .background(ZzzRecessed)
            .border(1.5.dp, border, shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            category.vector,
            contentDescription = null,
            modifier = Modifier.size(21.dp),
            tint = iconTint
        )
    }
}

private enum class ZzzCategoryIcon(
    private val path: String,
    vararg val aliases: String
) {
    FOOD(
        "M3,3 V9 Q3,12 7,12 Q11,12 11,9 V3 M7,3 V21 M18,21 V12 H15 V8 Q15,4 20,3 V21",
        "餐饮", "早餐", "午餐", "晚餐", "零食", "美食", "饮品"
    ),
    TRANSIT(
        "M5,6 Q5,4 7,4 H17 Q19,4 19,6 V15 Q19,17 17,17 H7 Q5,17 5,15 Z M5,11 H19 M8,14 H8.1 M16,14 H16.1 M8,18 L6,21 M16,18 L18,21",
        "交通", "地铁", "公交", "打车", "出行", "加油"
    ),
    SHOPPING(
        "M4,8 H20 L21,21 H3 Z M8,8 V6 A4,4 0 0,1 16,6 V8",
        "购物", "服饰", "日用品"
    ),
    HOUSE(
        "M3,11 L12,3 L21,11 M5,10 V21 H19 V10 M10,21 V14 H14 V21",
        "居住", "房租", "水电", "住房"
    ),
    PLAY(
        "M7,8 H17 Q20,8 21,12 L22,16 Q22,20 19,18 L16,15 H8 L5,18 Q2,20 2,16 L3,12 Q4,8 7,8 Z M6,12 H10 M8,10 V14 M16,11 H16.1 M18,13 H18.1",
        "娱乐", "游戏", "电影"
    ),
    MEDICAL(
        "M5,3 H19 Q21,3 21,5 V19 Q21,21 19,21 H5 Q3,21 3,19 V5 Q3,3 5,3 Z M12,7 V17 M7,12 H17",
        "医疗", "药品", "健康"
    ),
    BOOK(
        "M12,7 Q8,3 3,5 V19 Q8,17 12,21 Q16,17 21,19 V5 Q16,3 12,7 Z M12,7 V21",
        "教育", "书籍", "学习"
    ),
    GIFT(
        "M3,9 H21 V13 H3 Z M5,13 V21 H19 V13 M12,9 V21 M12,9 C5,9 5,3 8,4 C10,4 11,7 12,9 M12,9 C19,9 19,3 16,4 C14,4 13,7 12,9",
        "人情", "红包", "礼物", "礼金"
    ),
    WALLET(
        "M3,8 L16,3 L18,7 M4,7 H19 Q21,7 21,9 V19 Q21,21 19,21 H5 Q3,21 3,19 V9 Q3,7 4,7 Z M21,12 H16 Q14,12 14,15 Q14,17 16,17 H21 M17,14.5 H17.1",
        "工资", "奖金", "兼职", "理财", "退款", "收入"
    ),
    RECEIPT(
        "M5,3 L8,5 L12,3 L16,5 L19,3 V21 L16,19 L12,21 L8,19 L5,21 Z M9,9 H15 M9,13 H15 M9,17 H13",
        "其他"
    );

    val vector: ImageVector by lazy {
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).addPath(
            pathData = PathParser().parsePathString(path).toNodes(),
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2.4f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ).build()
    }
}
