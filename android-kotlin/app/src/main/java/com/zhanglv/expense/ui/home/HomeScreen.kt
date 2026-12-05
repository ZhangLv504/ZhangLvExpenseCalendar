package com.zhanglv.expense.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import com.zhanglv.expense.ui.theme.LocalAppThemeStyle
import com.zhanglv.expense.ui.theme.ZzzDisplayStyle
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
                        MonthPicker(
                            text = "${state.year}年${state.month}月",
                            canGoNext = canGoNext,
                            onPrevious = viewModel::previousMonth,
                            onNext = viewModel::nextMonth,
                            color = MaterialTheme.colorScheme.onSurface
                        )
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
    var menuExpanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().background(theme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (theme == AppThemeStyle.ZENLESS) {
                Box(Modifier.weight(1f).padding(vertical = 9.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        modifier = Modifier
                            .graphicsLayer { rotationZ = -3f }
                            .drawBehind {
                                val depth = 6.dp.toPx()
                                translate(left = size.width * 0.08f, top = size.height) {
                                    drawOutline(
                                        ZzzBrushShape.createOutline(
                                            Size(size.width * 0.84f, depth), layoutDirection, this
                                        ),
                                        ZzzAcidGreen
                                    )
                                }
                            }
                            .padding(horizontal = 4.dp),
                        style = ZzzDisplayStyle.copy(fontSize = 34.sp),
                        color = Color.White
                    )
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
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "更多", tint = theme.text)
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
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
    val shape = MaterialTheme.shapes.small
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                val titlePlate = when (theme) {
                    AppThemeStyle.ZENLESS -> Modifier
                        .graphicsLayer { rotationZ = -3f }
                        .background(Color.White, ZzzStickerShape)
                    AppThemeStyle.GENSHIN -> Modifier.background(theme.surface, shape)
                    else -> Modifier
                }
                Text(
                    "最近流水",
                    modifier = if (theme == AppThemeStyle.ZENLESS) {
                        titlePlate.padding(horizontal = 13.dp, vertical = 7.dp)
                    } else {
                        titlePlate.padding(horizontal = 10.dp, vertical = 4.dp)
                    },
                    style = if (theme == AppThemeStyle.ZENLESS) {
                        ZzzDisplayStyle.copy(fontSize = 19.sp)
                    } else {
                        homeTitleStyle(theme, section = true)
                    },
                    color = if (theme == AppThemeStyle.ZENLESS) Color.Black else theme.text
                )
            }
            IconButton(onClick = onToggleFilters) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = when {
                        showFilters -> "收起搜索与筛选"
                        filterActive -> "搜索与筛选，已筛选"
                        else -> "搜索与筛选"
                    },
                    tint = when {
                        !filterActive -> theme.text
                        theme == AppThemeStyle.ZENLESS -> ZzzAcidGreen
                        else -> theme.selection
                    }
                )
            }
        }
        if (showFilters) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    HomeViewModel.TYPE_ALL to "全部",
                    TxType.EXPENSE.code to "支出",
                    TxType.INCOME.code to "收入"
                ).forEach { (code, label) ->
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

@Composable
private fun DayHeader(day: DayGroup) {
    val colors = MaterialTheme.colorScheme
    val weekday = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINA)
    val totals = buildList {
        if (day.incomeCents > 0) add("收 ${day.incomeText.asYuan()}")
        if (day.expenseCents > 0) add("支 ${day.expenseText.asYuan()}")
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "${day.date.monthValue}月${day.date.dayOfMonth}日 $weekday",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant
        )
        Text(
            totals.joinToString("  "),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun RecordRow(record: TransactionRecord, onClick: () -> Unit) {
    val theme = LocalAppThemeStyle.current
    val zzz = theme == AppThemeStyle.ZENLESS
    val shape = if (zzz) RectangleShape else MaterialTheme.shapes.small
    val income = record.type == TxType.INCOME
    val timeline = theme == AppThemeStyle.WUTHERING
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (zzz) Color(0xFF100F11) else theme.surface)
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .drawBehind {
                if (zzz) {
                    val y = size.height - 0.5.dp.toPx()
                    drawLine(
                        Color.White.copy(alpha = 0.36f),
                        Offset(10.dp.toPx(), y),
                        Offset(size.width - 10.dp.toPx(), y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                if (timeline) {
                    val x = 9.dp.toPx()
                    drawLine(theme.selection.copy(alpha = 0.34f), Offset(x, 0f), Offset(x, size.height))
                    drawCircle(theme.selection, 2.5.dp.toPx(), Offset(x, size.height / 2))
                }
            }
            .padding(start = if (timeline) 20.dp else 12.dp, end = 12.dp, top = 9.dp, bottom = 9.dp),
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
            Text(record.categoryName, style = MaterialTheme.typography.bodyLarge, color = theme.text)
            if (record.note.isNotBlank()) {
                Text(
                    record.note, style = MaterialTheme.typography.bodySmall, color = theme.mutedText,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            record.signedAmountText.asYuan(),
            modifier = Modifier.weight(0.9f),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (income && !zzz) theme.selection else theme.text,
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
    val paperBar = theme == AppThemeStyle.ZENLESS
    val bar = if (paperBar) Color.White else theme.surface
    val unselected = if (paperBar) Color.Black else theme.mutedText
    val selectedBackground = if (paperBar) ZzzAcidGreen else theme.selection
    val selectedForeground = if (paperBar) Color.Black else theme.background
    Column(Modifier.background(bar)) {
        HorizontalDivider(color = theme.outline.copy(alpha = 0.5f))
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                .selectableGroup().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Top
        ) {
            LedgerTab(Modifier.weight(1f), "首页", !showLedger, unselected, selectedBackground, selectedForeground, onHome) {
                Icon(Icons.Default.Home, contentDescription = null)
            }
            LedgerTab(Modifier.weight(1f), "账单", showLedger, unselected, selectedBackground, selectedForeground, onLedger) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
            }
            LedgerTab(Modifier.weight(1f), "统计", false, unselected, selectedBackground, selectedForeground, onStats) { tint ->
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
            LedgerTab(Modifier.weight(1f), "日历", false, unselected, selectedBackground, selectedForeground, onCalendar) {
                Icon(Icons.Default.DateRange, contentDescription = null)
            }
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
    val shape = if (zzz) ZzzTabStickerShape else MaterialTheme.shapes.small
    val tint = if (selected) selectedForeground else defaultColor
    val background = Modifier.background(if (selected) selectedBackground else Color.Transparent, shape)
    Column(
        modifier = modifier
            .then(if (zzz) Modifier else Modifier.clip(shape))
            .then(background)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = 53.dp)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides tint) {
            icon(tint)
        }
        Text(
            label,
            style = if (zzz) ZzzDisplayStyle.copy(fontSize = 13.sp) else MaterialTheme.typography.labelMedium,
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
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ZzzMonthSticker(
            text = "${state.year}年${state.month}月",
            canGoNext = canGoNext,
            onPrevious = onPrevious,
            onNext = onNext,
            modifier = Modifier.align(Alignment.End).padding(end = 4.dp)
        )
        ZzzAssetCard(state)
        ZzzAddRecordButton(onClick = onAddRecord)
    }
}

@Composable
internal fun ZzzMonthSticker(
    text: String,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = IconButtonDefaults.iconButtonColors(
        contentColor = Color.Black,
        disabledContentColor = Color.Black.copy(alpha = 0.40f)
    )
    Row(
        modifier = modifier
            .widthIn(max = 220.dp)
            .graphicsLayer { rotationZ = -3f }
            .background(ZzzAcidGreen, ZzzStickerShape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious, colors = colors) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上个月")
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f, fill = false),
            style = ZzzDisplayStyle.copy(fontSize = 16.sp),
            textAlign = TextAlign.Center,
            color = Color.Black
        )
        IconButton(onClick = onNext, enabled = canGoNext, colors = colors) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下个月")
        }
    }
}

@Composable
private fun ZzzAssetCard(state: HomeUiState) {
    val balance = state.balanceText.asYuan()
    val amountSize = when {
        balance.length > 18 -> 29.sp
        balance.length > 12 -> 38.sp
        else -> 57.sp
    }

    Box(Modifier.fillMaxWidth()) {
        Box(
            Modifier.matchParentSize()
                .clip(ZzzAssetCardShape)
                .background(Color.White)
        ) {
            ZzzCardBackdrop(Modifier.matchParentSize())
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, top = 32.dp, end = 22.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "本月结余",
                modifier = Modifier
                    .graphicsLayer { rotationZ = -3f }
                    .zzzHighlightBand()
                    .padding(horizontal = 4.dp),
                style = ZzzDisplayStyle.copy(fontSize = 22.sp),
                color = Color.Black
            )
            Text(
                text = balance,
                modifier = Modifier.zzzHighlightBand().padding(horizontal = 4.dp, vertical = 4.dp),
                style = ZzzDisplayStyle.copy(
                    fontSize = amountSize,
                    letterSpacing = (-0.5).sp,
                    fontFeatureSettings = "tnum"
                ),
                color = Color.Black
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZzzSummaryValue("收入", state.incomeText.asYuan(), Modifier.weight(1f))
                Canvas(Modifier.size(width = 15.dp, height = 47.dp)) {
                    drawLine(
                        color = Color.Black,
                        start = Offset(size.width * 0.06f, size.height * 0.97f),
                        end = Offset(size.width * 0.94f, size.height * 0.03f),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
                ZzzSummaryValue("支出", state.expenseText.asYuan(), Modifier.weight(1f))
            }
        }
    }
}

private fun Modifier.zzzHighlightBand(): Modifier = drawBehind {
    val bandSize = Size(size.width, size.height * 0.34f)
    translate(top = size.height * 0.66f) {
        drawOutline(ZzzBrushShape.createOutline(bandSize, layoutDirection, this), ZzzAcidGreen)
    }
}

@Composable
private fun ZzzSummaryValue(label: String, value: String, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = ZzzDisplayStyle.copy(fontSize = 16.sp), color = Color.Black)
        Text(
            value,
            style = ZzzDisplayStyle.copy(fontSize = 22.sp, fontFeatureSettings = "tnum"),
            color = Color.Black
        )
    }
}

@Composable
private fun ZzzCardBackdrop(modifier: Modifier) {
    Box(modifier) {
        Image(
            painter = painterResource(R.drawable.theme_street_print),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth(0.65f)
                .height(100.dp),
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomEnd,
            alpha = 0.24f
        )
        Canvas(Modifier.matchParentSize()) {
            val step = 4.5.dp.toPx()
            for (column in 0..21) {
                for (row in 0..13) {
                    if (column + row > 21) continue
                    val x = size.width - (column + 0.5f) * step
                    val y = (row + 0.5f + column * 0.18f) * step
                    val alpha = 0.31f * (1f - (column + row) / 25f)
                    drawCircle(Color.Black.copy(alpha = alpha), 0.86.dp.toPx(), Offset(x, y))
                    if (column + row < 10) {
                        drawCircle(
                            Color.Black.copy(alpha = alpha * 0.7f),
                            0.76.dp.toPx(),
                            Offset(size.width - x, size.height - y)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZzzAddRecordButton(onClick: () -> Unit) {
    ZzzPressButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        minHeight = 62.dp,
        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 12.dp)
    ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(25.dp))
        Text(
            text = "记一笔",
            modifier = Modifier.graphicsLayer { rotationZ = -2f },
            style = ZzzDisplayStyle.copy(fontSize = 25.sp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun ZzzCategoryBadge(categoryName: String, income: Boolean) {
    val label = categoryName.trim()
    val category = ZzzCategoryIcon.entries.firstOrNull { label in it.aliases }
        ?: if (income) ZzzCategoryIcon.WALLET else ZzzCategoryIcon.RECEIPT

    Box(Modifier.size(36.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
        Icon(category.vector, contentDescription = null, modifier = Modifier.size(22.dp), tint = Color.Black)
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
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.4f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ).build()
    }
}
