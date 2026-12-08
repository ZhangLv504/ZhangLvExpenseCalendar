package com.zhanglv.expense.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.R
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.data.VoiceSettings
import com.zhanglv.expense.domain.Money
import com.zhanglv.expense.domain.TransactionRecord
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.speech.CloudVoiceService
import com.zhanglv.expense.speech.VoiceDraftHolder
import com.zhanglv.expense.ui.assets.PrivateAssetsPanel
import com.zhanglv.expense.ui.voice.VoiceCaptureDialog
import com.zhanglv.expense.ui.voice.VoiceMicIcon
import com.zhanglv.expense.ui.theme.AppThemeStyle
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.LocalAppThemeStyle
import com.zhanglv.expense.ui.theme.ZzzBangbooMascot
import com.zhanglv.expense.ui.theme.ZzzBangbooMood
import com.zhanglv.expense.ui.theme.ZzzBangbooSpeechPill
import com.zhanglv.expense.ui.theme.ZzzCircleIconButton
import com.zhanglv.expense.ui.theme.ZzzDisplayStyle
import com.zhanglv.expense.ui.theme.ZzzEmptyState
import com.zhanglv.expense.ui.theme.ZzzHeroShadow
import com.zhanglv.expense.ui.theme.ZzzItalicDisplayStyle
import com.zhanglv.expense.ui.theme.ZzzMonoTagStyle
import com.zhanglv.expense.ui.theme.ZzzMonthPill
import com.zhanglv.expense.ui.theme.ZzzPressButton
import com.zhanglv.expense.ui.theme.ZzzRecPill
import com.zhanglv.expense.ui.theme.ZzzSegmentedRail
import com.zhanglv.expense.ui.theme.ZzzTitleShadow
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
    voiceSettings: VoiceSettings? = null,
    voiceDraftHolder: VoiceDraftHolder? = null,
    cloudVoiceService: CloudVoiceService? = null,
    onOpenVoiceSettings: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(repository))
) {
    val zzz = LocalAppThemeStyle.current == AppThemeStyle.ZENLESS
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ledger by viewModel.ledgerState.collectAsStateWithLifecycle()
    val canGoNext by viewModel.canGoNextMonth.collectAsStateWithLifecycle()
    val canGoNextDay by viewModel.canGoNextDay.collectAsStateWithLifecycle()
    val searchText by viewModel.searchKeyword.collectAsStateWithLifecycle()
    val filterType by viewModel.filterType.collectAsStateWithLifecycle()
    val updateReminder by viewModel.privateUpdateReminder.collectAsStateWithLifecycle()
    val homeListState = rememberLazyListState()
    val ledgerListState = rememberLazyListState()
    var showLedger by rememberSaveable { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var privateMode by rememberSaveable { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    val onVoiceRecord: (() -> Unit)? = if (voiceSettings != null && cloudVoiceService != null) {
        { showVoiceDialog = true }
    } else {
        null
    }
    BackHandler(enabled = showLedger && !privateMode) { showLedger = false }
    BackHandler(enabled = privateMode) { privateMode = false }
    // 账单页按天浏览时，统计/日历跟随正在查看的那一天所属月份。
    val browseYear = if (showLedger) ledger.date.year else state.year
    val browseMonth = if (showLedger) ledger.date.monthValue else state.month

    Scaffold(
        topBar = {
            HomeHeader(
                onManageCategories = onManageCategories,
                onOpenBackup = onOpenBackup,
                onOpenTheme = onOpenTheme,
                onOpenVoiceSettings = onOpenVoiceSettings,
                privateMode = privateMode,
                onTogglePrivateMode = {
                    privateMode = !privateMode
                    if (privateMode) showLedger = false
                }
            )
        },
        bottomBar = {
            if (!privateMode) {
                HomeNavigation(
                    showLedger = showLedger,
                    onHome = { showLedger = false },
                    onLedger = { showLedger = true },
                    onCalendar = { onOpenCalendar(browseYear, browseMonth) },
                    onStats = { onOpenStats(browseYear, browseMonth) }
                )
            }
        }
    ) { padding ->
        if (privateMode) {
            PrivateAssetsPanel(
                repository = repository,
                onExit = { privateMode = false },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding)
            )
        } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (zzz && !showLedger) Modifier.zzzWallpaper() else Modifier)
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (zzz && showLedger) {
                ZzzVoidHunterBackdrop(Modifier.matchParentSize())
            }
            LazyColumn(
                state = if (showLedger) ledgerListState else homeListState,
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().fillMaxHeight(),
                contentPadding = PaddingValues(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showLedger) {
                    item(key = "ledger-day") {
                        if (zzz) {
                            ZzzVoidHunterLedgerHeader(
                                dateText = ledgerDayText(ledger.date, compact = true),
                                canGoNext = canGoNextDay,
                                onPrevious = viewModel::previousDay,
                                onNext = viewModel::nextDay
                            )
                        } else {
                            PeriodPicker(
                                text = ledgerDayText(ledger.date, compact = false),
                                canGoNext = canGoNextDay,
                                onPrevious = viewModel::previousDay,
                                onNext = viewModel::nextDay,
                                color = MaterialTheme.colorScheme.onSurface,
                                previousDescription = "前一天",
                                nextDescription = "后一天"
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
                            onAddRecord = onAddRecord,
                            onVoiceRecord = onVoiceRecord,
                            updateReminder = updateReminder
                        )
                    }
                } else {
                    item(key = "month-overview") {
                        MonthOverview(
                            state = state,
                            canGoNext = canGoNext,
                            onPrevious = viewModel::previousMonth,
                            onNext = viewModel::nextMonth,
                            onAddRecord = onAddRecord,
                            onVoiceRecord = onVoiceRecord
                        )
                    }
                }
                item(key = "records-header") {
                    RecordListHeader(
                        title = if (showLedger) "当日流水" else "最近流水",
                        showFilters = showFilters,
                        filterActive = state.filterActive,
                        onToggleFilters = { showFilters = !showFilters },
                        searchText = searchText,
                        onSearchChange = viewModel::setSearchKeyword,
                        filterType = filterType,
                        onFilter = viewModel::setFilterType
                    )
                }
                if (showLedger) {
                    if (ledger.records.isEmpty()) {
                        item(key = "empty") {
                            EmptyRecordsMessage(
                                message = if (state.filterActive) "没有符合条件的账目" else "当天暂无账目",
                                zzz = zzz
                            )
                        }
                    } else {
                        item(key = "ledger-summary") {
                            DayHeader(
                                date = ledger.date,
                                incomeCents = ledger.incomeCents,
                                expenseCents = ledger.expenseCents
                            )
                        }
                        items(ledger.records, key = { "tx-${it.id}" }) { record ->
                            RecordRow(
                                record = record,
                                translucent = zzz,
                                onClick = { onEditRecord(record.id) }
                            )
                        }
                    }
                } else {
                    if (state.days.isEmpty()) {
                        item(key = "empty") {
                            EmptyRecordsMessage(
                                message = if (state.monthEmpty) {
                                    "本月暂无账目，点击「记一笔」开始记录"
                                } else {
                                    "没有符合条件的账目"
                                },
                                zzz = zzz
                            )
                        }
                    }
                    state.days.forEach { day ->
                        item(key = "day-${day.date}") {
                            DayHeader(
                                date = day.date,
                                incomeCents = day.incomeCents,
                                expenseCents = day.expenseCents
                            )
                        }
                        items(day.records, key = { "tx-${it.id}" }) { record ->
                            RecordRow(
                                record = record,
                                translucent = zzz && showLedger,
                                onClick = { onEditRecord(record.id) }
                            )
                        }
                    }
                }
            }
        }
        }
    }

    if (showVoiceDialog && voiceSettings != null && cloudVoiceService != null) {
        VoiceCaptureDialog(
            voiceSettings = voiceSettings,
            cloudVoiceService = cloudVoiceService,
            repository = repository,
            onDraftReady = { draft ->
                showVoiceDialog = false
                voiceDraftHolder?.submit(draft)
                onAddRecord()
            },
            onOpenSettings = onOpenVoiceSettings,
            onDismiss = { showVoiceDialog = false }
        )
    }
}

/** 账单页日期文案：ZZZ 用紧凑点分格式，其余主题用中文年月日。 */
private fun ledgerDayText(date: LocalDate, compact: Boolean): String {
    val weekday = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINA)
    return if (compact) {
        val month = date.monthValue.toString().padStart(2, '0')
        val day = date.dayOfMonth.toString().padStart(2, '0')
        "${date.year}.$month.$day $weekday"
    } else {
        "${date.year}年${date.monthValue}月${date.dayOfMonth}日 $weekday"
    }
}

@Composable
private fun EmptyRecordsMessage(message: String, zzz: Boolean) {
    if (zzz) {
        ZzzEmptyState(text = message)
    } else {
        Text(
            text = message,
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/** 账单页背景：最新虚狩「挽昼（Sunbringer）」三位一体透明立绘 + 斜纹暗调背景 + 渐变遮罩 + 扫描线。 */
@Composable
private fun ZzzVoidHunterBackdrop(modifier: Modifier = Modifier) {
    Box(modifier.zzzWallpaper()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ZzzCyan.copy(alpha = 0.14f),
                            ZzzSignalOrange.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    )
                )
        )
        Image(
            painter = painterResource(R.drawable.zzz_void_hunter_sunbringer),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 6.dp),
            contentScale = ContentScale.FillWidth,
            alignment = Alignment.TopCenter
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.32f to ZzzBgDeep.copy(alpha = 0.12f),
                        0.60f to ZzzBgDeep.copy(alpha = 0.68f),
                        0.86f to ZzzBgDeep.copy(alpha = 0.92f),
                        1.0f to ZzzBgDeep
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zzzCrtScanlines(lineColor = Color.Black.copy(alpha = 0.10f), step = 4.dp)
        )
    }
}

/** 账单页顶部的角色透视窗 + 虚狩「挽昼」铭牌 + 日期切换胶囊。 */
@Composable
private fun ZzzVoidHunterLedgerHeader(
    dateText: String,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .zzzViewfinderCorners(color = ZzzBorderBright.copy(alpha = 0.7f), inset = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .clip(ZzzTagShape)
                    .background(ZzzCrtScreen.copy(alpha = 0.84f))
                    .border(1.dp, ZzzBorderMetal, ZzzTagShape)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    Modifier
                        .width(3.dp)
                        .height(22.dp)
                        .background(ZzzCyan, RoundedCornerShape(2.dp))
                )
                Column {
                    Text(
                        text = "VOID HUNTER // 虚狩",
                        style = ZzzMonoTagStyle.copy(fontSize = 9.sp),
                        color = ZzzAcidGreen
                    )
                    Text(
                        text = "挽昼 · SUNBRINGER",
                        style = ZzzItalicDisplayStyle.copy(fontSize = 13.sp, shadow = ZzzTitleShadow),
                        color = ZzzInkWhite
                    )
                }
            }
        }
        ZzzMonthPill(
            text = dateText,
            canGoNext = canGoNext,
            onPrevious = onPrevious,
            onNext = onNext,
            previousDescription = "前一天",
            nextDescription = "后一天"
        )
    }
}

@Composable
private fun HomeHeader(
    onManageCategories: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    privateMode: Boolean,
    onTogglePrivateMode: () -> Unit
) {
    val theme = LocalAppThemeStyle.current
    val zzz = theme == AppThemeStyle.ZENLESS
    var menuExpanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().background(theme.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (zzz) {
                        Modifier.zzzDiagonalStripes(
                            stripeColor = Color.White.copy(alpha = 0.025f),
                            spacing = 14.dp,
                            strokeWidth = 5.dp
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (zzz) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ZzzBangbooMascot(
                        modifier = Modifier.size(32.dp),
                        mood = ZzzBangbooMood.HAPPY,
                        showBody = false
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = ZzzItalicDisplayStyle.copy(fontSize = 24.sp, shadow = ZzzTitleShadow),
                        color = ZzzInkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ZzzRecPill(
                        label = if (privateMode) "PRIVATE" else "REC",
                        dotColor = ZzzSignalOrange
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
                if (zzz) {
                    ZzzThreeDotMenuButton(
                        expanded = menuExpanded,
                        onClick = { menuExpanded = !menuExpanded }
                    )
                    ZzzQuickMenuPopup(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        onManageCategories = onManageCategories,
                        onOpenBackup = onOpenBackup,
                        onOpenTheme = onOpenTheme,
                        onOpenVoiceSettings = onOpenVoiceSettings,
                        privateMode = privateMode,
                        onTogglePrivateMode = onTogglePrivateMode
                    )
                } else {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "更多", tint = theme.text)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (privateMode) "退出私密模式" else "私密模式") },
                            onClick = {
                                menuExpanded = false
                                onTogglePrivateMode()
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
                        DropdownMenuItem(
                            text = { Text("主题风格") },
                            onClick = {
                                menuExpanded = false
                                onOpenTheme()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("语音设置") },
                            onClick = {
                                menuExpanded = false
                                onOpenVoiceSettings()
                            }
                        )
                    }
                }
            }
        }
        if (zzz) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(ZzzBorderMuted)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.width(48.dp).height(2.dp).background(ZzzAcidGreen))
                    Box(Modifier.width(16.dp).height(2.dp).background(ZzzSignalOrange))
                }
            }
        } else if (theme == AppThemeStyle.ARKNIGHTS) {
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = theme.outline)
        }
    }
}

/** 绝区零风格右上角三点按钮：斜角硬件框 + 撞色三点指示，展开态切换为流动荧绿胶囊。 */
@Composable
private fun ZzzThreeDotMenuButton(
    expanded: Boolean,
    onClick: () -> Unit
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "zzz menu btn scale"
    )
    val stripePhase = if (expanded) rememberZzzStripePhase() else 0f

    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 38.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .zzzHardShadow(ZzzTagShape, 2.dp)
            .clip(ZzzTagShape)
            .background(if (expanded) ZzzAcidGreen else ZzzSurfaceHigh)
            .then(
                if (expanded) {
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
            .zzzHardwareBorder(
                shape = ZzzTagShape,
                outerColor = ZzzBorderHard,
                innerColor = if (expanded) ZzzBorderHard else ZzzBorderMetal,
                outerWidth = 2.dp,
                innerWidth = 1.2.dp
            )
            .clickable(
                interactionSource = interactions,
                indication = null,
                role = Role.Button,
                onClickLabel = "更多",
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val dotColors = if (expanded) {
                listOf(ZzzBorderHard, ZzzBorderHard, ZzzBorderHard)
            } else {
                listOf(ZzzAcidGreen, ZzzInkWhite, ZzzSignalOrange)
            }
            dotColors.forEachIndexed { index, color ->
                val xShift = when (index) {
                    0 -> (-2).dp
                    2 -> 2.dp
                    else -> 0.dp
                }
                Box(
                    Modifier
                        .offset(x = xShift)
                        .size(4.5.dp)
                        .background(color, CircleShape)
                )
            }
        }
    }
}

/** 绝区零风快捷终端弹窗（替代原生 DropdownMenu）。 */
@Composable
private fun ZzzQuickMenuPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    onManageCategories: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    privateMode: Boolean,
    onTogglePrivateMode: () -> Unit
) {
    if (!expanded) return
    val offsetY = with(LocalDensity.current) { 46.dp.roundToPx() }
    Popup(
        alignment = Alignment.TopEnd,
        offset = IntOffset(0, offsetY),
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true)
    ) {
        Column(
            modifier = Modifier
                .width(250.dp)
                .zzzHardShadow(ZzzPanelShape, 5.dp)
                .clip(ZzzPanelShape)
                .background(ZzzSurface)
                .zzzHardwareBorder(
                    shape = ZzzPanelShape,
                    outerColor = ZzzBorderHard,
                    innerColor = ZzzBorderMetal,
                    outerWidth = 2.5.dp,
                    innerWidth = 1.2.dp
                )
        ) {
            // 菜单顶栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZzzSurfaceHigh)
                    .zzzDiagonalStripes(
                        stripeColor = Color.White.copy(alpha = 0.045f),
                        spacing = 10.dp,
                        strokeWidth = 3.dp
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ZzzBangbooMascot(
                    modifier = Modifier.size(28.dp),
                    mood = ZzzBangbooMood.HAPPY,
                    showBody = false
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "快捷菜单",
                        style = ZzzItalicDisplayStyle.copy(fontSize = 15.sp, shadow = ZzzTitleShadow),
                        color = ZzzInkWhite
                    )
                    Text(
                        text = "QUICK MENU // 01",
                        style = ZzzMonoTagStyle.copy(fontSize = 8.sp),
                        color = ZzzInkMuted
                    )
                }
                ZzzRecPill(label = "SYS", dotColor = ZzzAcidGreen)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(ZzzBorderMuted)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.width(40.dp).height(2.dp).background(ZzzAcidGreen))
                    Box(Modifier.width(14.dp).height(2.dp).background(ZzzSignalOrange))
                }
            }

            // 4 个绝区零机能菜单项
            Column(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ZzzMenuActionRow(
                    index = "01",
                    title = "分类管理",
                    subtitle = "TAGS // 收支分类",
                    accent = ZzzAcidGreen,
                    iconType = 0,
                    onClick = {
                        onDismissRequest()
                        onManageCategories()
                    }
                )
                ZzzMenuActionRow(
                    index = "02",
                    title = "备份与恢复",
                    subtitle = "ARCHIVE // 账本快照",
                    accent = ZzzSignalOrange,
                    iconType = 1,
                    onClick = {
                        onDismissRequest()
                        onOpenBackup()
                    }
                )
                ZzzMenuActionRow(
                    index = "03",
                    title = "主题风格",
                    subtitle = "THEME // 界面换肤",
                    accent = ZzzCyan,
                    iconType = 2,
                    onClick = {
                        onDismissRequest()
                        onOpenTheme()
                    }
                )
                ZzzMenuActionRow(
                    index = "04",
                    title = if (privateMode) "退出私密模式" else "私密模式",
                    subtitle = if (privateMode) "PRIVATE // 返回普通首页" else "PRIVATE // 财产信息",
                    accent = if (privateMode) ZzzSignalOrange else ZzzCyan,
                    iconType = 3,
                    onClick = {
                        onDismissRequest()
                        onTogglePrivateMode()
                    }
                )
                ZzzMenuActionRow(
                    index = "05",
                    title = "语音设置",
                    subtitle = "VOICE // 硅基流动识别",
                    accent = ZzzAcidGreen,
                    iconType = 4,
                    onClick = {
                        onDismissRequest()
                        onOpenVoiceSettings()
                    }
                )
            }

            // 菜单底注条
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZzzCrtScreen)
                    .zzzDiagonalStripes(
                        stripeColor = Color.White.copy(alpha = 0.03f),
                        spacing = 8.dp,
                        strokeWidth = 2.dp
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NEW ERIDU · 01",
                    style = ZzzMonoTagStyle.copy(fontSize = 8.sp),
                    color = ZzzInkMuted
                )
                Text(
                    text = "INTER-KNOT",
                    style = ZzzMonoTagStyle.copy(fontSize = 8.sp),
                    color = ZzzAcidGreen
                )
            }
        }
    }
}

@Composable
private fun ZzzMenuActionRow(
    index: String,
    title: String,
    subtitle: String,
    accent: Color,
    iconType: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ZzzSlotShape)
            .background(ZzzCrtScreen)
            .border(1.dp, ZzzBorderMetal, ZzzSlotShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            Modifier
                .width(4.dp)
                .height(30.dp)
                .background(accent, RoundedCornerShape(2.dp))
        )
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ZzzSurfaceHigh)
                .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(16.dp)) {
                val sw = 1.6.dp.toPx()
                when (iconType) {
                    0 -> {
                        // 标签几何符号
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(size.width * 0.14f, size.height * 0.22f),
                            size = Size(size.width * 0.72f, size.height * 0.56f),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                            style = Stroke(sw)
                        )
                        drawCircle(accent, 1.5.dp.toPx(), Offset(size.width * 0.34f, size.height * 0.5f))
                        drawLine(
                            accent,
                            Offset(size.width * 0.52f, size.height * 0.5f),
                            Offset(size.width * 0.72f, size.height * 0.5f),
                            strokeWidth = sw,
                            cap = StrokeCap.Round
                        )
                    }
                    1 -> {
                        // 录像带/磁盘存档符号
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(size.width * 0.14f, size.height * 0.22f),
                            size = Size(size.width * 0.72f, size.height * 0.56f),
                            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
                            style = Stroke(sw)
                        )
                        drawCircle(accent, 2.dp.toPx(), Offset(size.width * 0.36f, size.height * 0.5f), style = Stroke(sw * 0.85f))
                        drawCircle(accent, 2.dp.toPx(), Offset(size.width * 0.64f, size.height * 0.5f), style = Stroke(sw * 0.85f))
                    }
                    2 -> {
                        // 棱镜/皮肤色块符号
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        drawCircle(accent, size.minDimension * 0.36f, Offset(cx, cy), style = Stroke(sw))
                        drawCircle(accent, size.minDimension * 0.15f, Offset(cx, cy))
                    }
                    3 -> {
                        // 私密模式锁形符号
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(size.width * 0.2f, size.height * 0.46f),
                            size = Size(size.width * 0.6f, size.height * 0.42f),
                            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
                            style = Stroke(sw)
                        )
                        drawArc(
                            color = accent,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(size.width * 0.3f, size.height * 0.12f),
                            size = Size(size.width * 0.4f, size.height * 0.5f),
                            style = Stroke(sw)
                        )
                        drawCircle(accent, 1.6.dp.toPx(), Offset(size.width * 0.5f, size.height * 0.64f))
                    }
                    else -> {
                        // 语音麦克风轮廓符号
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(size.width * 0.34f, size.height * 0.12f),
                            size = Size(size.width * 0.32f, size.height * 0.44f),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                            style = Stroke(sw)
                        )
                        drawArc(
                            color = accent,
                            startAngle = 0f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(size.width * 0.22f, size.height * 0.26f),
                            size = Size(size.width * 0.56f, size.height * 0.44f),
                            style = Stroke(sw, cap = StrokeCap.Round)
                        )
                        drawLine(
                            accent,
                            Offset(size.width * 0.5f, size.height * 0.70f),
                            Offset(size.width * 0.5f, size.height * 0.88f),
                            strokeWidth = sw,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = index,
                    style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                    color = accent
                )
                Text(
                    text = title,
                    style = ZzzItalicDisplayStyle.copy(fontSize = 14.sp),
                    color = ZzzInkWhite,
                    maxLines = 1
                )
            }
            Text(
                text = subtitle,
                style = ZzzMonoTagStyle.copy(fontSize = 8.5.sp),
                color = ZzzInkMuted,
                maxLines = 1
            )
        }
        Text(
            text = "»",
            style = ZzzItalicDisplayStyle.copy(fontSize = 16.sp),
            color = accent
        )
    }
}

@Composable
private fun RecordListHeader(
    title: String,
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
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (zzz) {
                    LedgerSectionLabel(title)
                } else {
                    val titlePlate = if (theme == AppThemeStyle.GENSHIN) {
                        Modifier.background(theme.surface, shape)
                    } else {
                        Modifier
                    }
                    Text(
                        title,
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
                ZzzSegmentedRail(
                    options = listOf(
                        HomeViewModel.TYPE_ALL to "全部",
                        TxType.EXPENSE.code to "支出",
                        TxType.INCOME.code to "收入"
                    ),
                    selected = filterType,
                    onSelect = onFilter,
                    modifier = Modifier.fillMaxWidth()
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
}

@Composable
private fun DayHeader(date: LocalDate, incomeCents: Long, expenseCents: Long) {
    val zzz = LocalAppThemeStyle.current == AppThemeStyle.ZENLESS
    val colors = MaterialTheme.colorScheme
    val weekday = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINA)
    val totals = buildList {
        if (incomeCents > 0) add("收 ${Money.format(incomeCents).asYuan()}")
        if (expenseCents > 0) add("支 ${Money.format(expenseCents).asYuan()}")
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
                    .width(4.dp)
                    .height(14.dp)
                    .background(ZzzSignalOrange, RoundedCornerShape(2.dp))
            )
        }
        Text(
            "${date.monthValue}月${date.dayOfMonth}日 $weekday",
            modifier = Modifier.weight(1f),
            style = if (zzz) {
                ZzzItalicDisplayStyle.copy(fontSize = 13.sp, shadow = ZzzTitleShadow)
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
                ZzzMonoTagStyle.copy(fontSize = 11.sp)
            } else {
                MaterialTheme.typography.labelMedium
            },
            color = if (zzz) ZzzInkMuted else colors.onSurfaceVariant
        )
    }
}

@Composable
private fun RecordRow(
    record: TransactionRecord,
    translucent: Boolean = false,
    onClick: () -> Unit
) {
    val theme = LocalAppThemeStyle.current
    val zzz = theme == AppThemeStyle.ZENLESS
    val income = record.type == TxType.INCOME
    if (zzz) {
        val barColor = if (income) ZzzAcidGreen else ZzzSignalOrange
        val rowBg = if (translucent) ZzzSurface.copy(alpha = 0.84f) else ZzzSurface
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ZzzSlotShape)
                .background(rowBg)
                .zzzHardwareBorder(
                    shape = ZzzSlotShape,
                    outerColor = ZzzBorderHard,
                    innerColor = ZzzBorderMetal,
                    outerWidth = 1.5.dp,
                    innerWidth = 1.dp
                )
                .clickable(onClick = onClick)
                .heightIn(min = 62.dp)
                .padding(start = 10.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(34.dp)
                    .background(barColor, RoundedCornerShape(2.dp))
            )
            ZzzCategoryBadge(record.categoryName, income)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    record.categoryName,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = ZzzInkWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (record.note.isNotBlank()) {
                    Text(
                        record.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = ZzzInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(ZzzPillShape)
                    .background(ZzzCrtScreen)
                    .border(1.dp, ZzzBorderMuted, ZzzPillShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    record.signedAmountText.asYuan(),
                    style = ZzzItalicDisplayStyle.copy(fontSize = 15.sp, fontFeatureSettings = "tnum"),
                    color = if (income) ZzzAcidGreen else ZzzInkWhite,
                    maxLines = 1
                )
            }
        }
        return
    }

    val shape = MaterialTheme.shapes.small
    val timeline = theme == AppThemeStyle.WUTHERING
    val marker = if (income) theme.selection else theme.mutedText
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.surface)
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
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
                top = 9.dp,
                bottom = 9.dp
            ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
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
        Column(modifier = Modifier.weight(1f)) {
            Text(record.categoryName, style = MaterialTheme.typography.bodyLarge, color = theme.text)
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
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (income) theme.selection else theme.text,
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
        val dockShape = RoundedCornerShape(24.dp)
        Column(Modifier.fillMaxWidth().background(ZzzBgDeep)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(ZzzBorderMuted)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.width(48.dp).height(2.dp).background(ZzzAcidGreen))
                    Box(Modifier.width(16.dp).height(2.dp).background(ZzzSignalOrange))
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zzzHardShadow(dockShape, 3.dp)
                        .clip(dockShape)
                        .background(ZzzSurface)
                        .zzzHardwareBorder(dockShape)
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
    val stripePhase = if (zzz && selected) rememberZzzStripePhase() else 0f
    Column(
        modifier = modifier
            .clip(shape)
            .then(
                if (zzz && selected) {
                    Modifier
                        .background(selectedBackground, shape)
                        .zzzDiagonalStripes(
                            stripeColor = ZzzAcidGreenStripe,
                            spacing = 10.dp,
                            strokeWidth = 4.dp,
                            phase = stripePhase
                        )
                        .border(1.5.dp, ZzzBorderHard, shape)
                } else {
                    Modifier.background(if (selected) selectedBackground else Color.Transparent, shape)
                }
            )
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
    onAddRecord: () -> Unit,
    onVoiceRecord: (() -> Unit)? = null,
    updateReminder: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ZzzAssetCard(
            state = state,
            canGoNext = canGoNext,
            onPrevious = onPrevious,
            onNext = onNext,
            updateReminder = updateReminder
        )
        if (onVoiceRecord != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ZzzAddRecordButton(onClick = onAddRecord, modifier = Modifier.weight(1f))
                ZzzVoiceRecordButton(onClick = onVoiceRecord)
            }
        } else {
            ZzzAddRecordButton(onClick = onAddRecord, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ZzzAssetCard(
    state: HomeUiState,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    updateReminder: Boolean
) {
    val balance = state.balanceText.asYuan()
    val balanceNegative = state.balanceText.startsWith("-")
    val amountSize = when {
        balance.length > 18 -> 25.sp
        balance.length > 12 -> 33.sp
        else -> 42.sp
    }
    val pulse = rememberZzzPulseAlpha()
    var tipIndex by rememberSaveable { mutableIntStateOf(0) }
    val bangbooTips = when {
        updateReminder -> listOf("请更新私密资产数据")
        balanceNegative -> listOf(
            "本月支出已超收入，注意节流！",
            "打开「统计」看看主要花销去向",
            "伊埃斯会陪你一起控制预算"
        )
        else -> listOf(
            "本月结余健康，继续保持！",
            "点击下方「记一笔」快速入账",
            "去「账单」看看挽昼小姐吧~"
        )
    }
    val bangbooMood = when {
        updateReminder -> ZzzBangbooMood.ALERT
        balanceNegative -> ZzzBangbooMood.WORRIED
        else -> ZzzBangbooMood.HAPPY
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .zzzHardShadow(ZzzPanelShape, 4.dp)
            .clip(ZzzPanelShape)
            .background(ZzzSurface)
            .zzzHardwareBorder(
                shape = ZzzPanelShape,
                outerColor = ZzzBorderHard,
                innerColor = ZzzBorderMetal,
                outerWidth = 2.5.dp,
                innerWidth = 1.2.dp
            )
    ) {
        // 顶栏标题条：呼吸橙灯 + “本月结余” + INTER-LEDGER + 内嵌月份胶囊
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ZzzSurfaceHigh)
                .zzzDiagonalStripes(
                    stripeColor = Color.White.copy(alpha = 0.045f),
                    spacing = 10.dp,
                    strokeWidth = 3.dp
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(ZzzSignalOrange.copy(alpha = pulse), CircleShape)
                )
                Column {
                    Text(
                        text = "本月结余",
                        style = ZzzItalicDisplayStyle.copy(fontSize = 15.sp, shadow = ZzzTitleShadow),
                        color = ZzzInkWhite
                    )
                    Text(
                        text = "INTER-LEDGER",
                        style = ZzzMonoTagStyle.copy(fontSize = 8.sp),
                        color = ZzzInkMuted
                    )
                }
            }
            ZzzMonthPill(
                text = "${state.year}年${state.month}月",
                canGoNext = canGoNext,
                onPrevious = onPrevious,
                onNext = onNext
            )
        }

        HorizontalDivider(color = ZzzBorderMetal, thickness = 1.dp)

        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 中部 CRT 显像管主屏幕
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ZzzSlotShape)
                    .background(ZzzCrtScreen)
                    .zzzCrtScanlines()
                    .border(1.5.dp, ZzzBorderMetal, ZzzSlotShape)
                    .zzzViewfinderCorners(color = ZzzBorderBright)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HDD // NET",
                        style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                        color = ZzzAcidGreen
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Canvas(Modifier.size(width = 14.dp, height = 10.dp)) {
                            val barW = 3.dp.toPx()
                            val gap = 2.dp.toPx()
                            listOf(0.42f to ZzzAcidGreen, 0.70f to ZzzAcidGreen, 1f to ZzzSignalOrange)
                                .forEachIndexed { i, (fraction, color) ->
                                    val barH = size.height * fraction
                                    drawRect(
                                        color = color,
                                        topLeft = Offset(i * (barW + gap), size.height - barH),
                                        size = Size(barW, barH)
                                    )
                                }
                        }
                        Text(
                            text = String.format(Locale.US, "CH-%02d", state.month),
                            style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                            color = ZzzInkMuted
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        Modifier
                            .width(5.dp)
                            .height(44.dp)
                            .background(
                                if (balanceNegative) ZzzSignalOrange else ZzzAcidGreen,
                                RoundedCornerShape(3.dp)
                            )
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        val mainStyle = ZzzItalicDisplayStyle.copy(
                            fontSize = amountSize,
                            letterSpacing = (-0.5).sp,
                            fontFeatureSettings = "tnum"
                        )
                        Text(
                            text = balance,
                            modifier = Modifier.offset(x = 1.5.dp),
                            style = mainStyle,
                            color = if (balanceNegative) ZzzAlertRed.copy(alpha = 0.28f) else ZzzCyan.copy(alpha = 0.28f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = balance,
                            style = mainStyle.copy(shadow = ZzzHeroShadow),
                            color = if (balanceNegative) ZzzSignalOrange else ZzzInkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 底部收支双仪表舱
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZzzSummaryCabin(
                    label = "收入 · IN",
                    value = state.incomeText.asYuan(),
                    barColor = ZzzAcidGreen,
                    valueColor = ZzzAcidGreen,
                    modifier = Modifier.weight(1f)
                )
                ZzzSummaryCabin(
                    label = "支出 · OUT",
                    value = state.expenseText.asYuan(),
                    barColor = ZzzSignalOrange,
                    valueColor = ZzzInkWhite,
                    modifier = Modifier.weight(1f)
                )
            }

            // 01 号邦布互动小助手
            ZzzBangbooSpeechPill(
                text = bangbooTips[tipIndex % bangbooTips.size],
                mood = bangbooMood,
                onClick = { tipIndex++ },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ZzzSummaryCabin(
    label: String,
    value: String,
    barColor: Color,
    valueColor: Color,
    modifier: Modifier
) {
    Row(
        modifier = modifier
            .clip(ZzzSlotShape)
            .background(ZzzCrtScreen)
            .border(1.dp, ZzzBorderMuted, ZzzSlotShape)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .width(4.dp)
                .height(34.dp)
                .background(barColor, RoundedCornerShape(2.dp))
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                color = ZzzInkMuted
            )
            Text(
                text = value,
                style = ZzzItalicDisplayStyle.copy(fontSize = 18.sp, fontFeatureSettings = "tnum"),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ZzzAddRecordButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ZzzPressButton(
        onClick = onClick,
        modifier = modifier,
        minHeight = 60.dp,
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(ZzzBorderHard),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = ZzzAcidGreen
            )
        }
        Text(
            text = "记一笔",
            style = ZzzItalicDisplayStyle.copy(fontSize = 21.sp),
            color = ZzzBorderHard,
            textAlign = TextAlign.Center
        )
        Text(
            text = "»",
            style = ZzzItalicDisplayStyle.copy(fontSize = 22.sp),
            color = ZzzBorderHard
        )
    }
}

@Composable
private fun ZzzVoiceRecordButton(onClick: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "zzz voice btn scale"
    )
    Box(
        modifier = Modifier
            .size(60.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .zzzHardShadow(ZzzTagShape, 3.dp)
            .clip(ZzzTagShape)
            .background(ZzzSurfaceHigh)
            .zzzHardwareBorder(
                shape = ZzzTagShape,
                outerColor = ZzzBorderHard,
                innerColor = ZzzSignalOrange,
                outerWidth = 2.dp,
                innerWidth = 1.5.dp
            )
            .clickable(
                interactionSource = interactions,
                indication = null,
                role = Role.Button,
                onClickLabel = "语音记账",
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        VoiceMicIcon(
            tint = ZzzSignalOrange,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
internal fun ZzzCategoryBadge(categoryName: String, income: Boolean) {
    val label = categoryName.trim()
    val category = ZzzCategoryIcon.entries.firstOrNull { label in it.aliases }
        ?: if (income) ZzzCategoryIcon.WALLET else ZzzCategoryIcon.RECEIPT
    val shape = RoundedCornerShape(12.dp)
    val border = if (income) ZzzAcidGreen.copy(alpha = 0.8f) else ZzzBorderMetal
    val iconTint = if (income) ZzzAcidGreen else ZzzInkWhite

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(shape)
            .background(ZzzCrtScreen)
            .zzzCrtScanlines()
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
