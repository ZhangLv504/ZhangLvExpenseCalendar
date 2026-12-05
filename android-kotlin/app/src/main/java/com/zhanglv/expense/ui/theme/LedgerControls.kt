package com.zhanglv.expense.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzAcidGreenStripe
import com.zhanglv.expense.ui.home.ZzzAlertRed
import com.zhanglv.expense.ui.home.ZzzBgDeep
import com.zhanglv.expense.ui.home.ZzzBorderBright
import com.zhanglv.expense.ui.home.ZzzBorderHard
import com.zhanglv.expense.ui.home.ZzzBorderMetal
import com.zhanglv.expense.ui.home.ZzzBorderMuted
import com.zhanglv.expense.ui.home.ZzzCrtScreen
import com.zhanglv.expense.ui.home.ZzzInkMuted
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.ZzzInputShape
import com.zhanglv.expense.ui.home.ZzzPanelShape
import com.zhanglv.expense.ui.home.ZzzPillShape
import com.zhanglv.expense.ui.home.ZzzRecessed
import com.zhanglv.expense.ui.home.ZzzSignalOrange
import com.zhanglv.expense.ui.home.ZzzSurface
import com.zhanglv.expense.ui.home.ZzzSurfaceHigh
import com.zhanglv.expense.ui.home.rememberZzzPulseAlpha
import com.zhanglv.expense.ui.home.rememberZzzStripePhase
import com.zhanglv.expense.ui.home.zzzCrtScanlines
import com.zhanglv.expense.ui.home.zzzDiagonalStripes
import com.zhanglv.expense.ui.home.zzzHardShadow
import com.zhanglv.expense.ui.home.zzzHardwareBorder
import com.zhanglv.expense.ui.home.zzzHazardBar
import com.zhanglv.expense.ui.home.zzzViewfinderCorners

private val ZzzDisplayFontFamily = FontFamily.SansSerif

internal val ZzzHeroShadow = Shadow(Color.Black, Offset(4f, 4f), 0f)
internal val ZzzTitleShadow = Shadow(Color.Black, Offset(2f, 2f), 0f)

internal val ZzzDisplayStyle = TextStyle(
    fontFamily = ZzzDisplayFontFamily,
    fontWeight = FontWeight.Black,
    lineHeight = 1.12.em
)

internal val ZzzItalicDisplayStyle = ZzzDisplayStyle.copy(
    textGeometricTransform = TextGeometricTransform(scaleX = 0.96f, skewX = -0.14f)
)

internal val ZzzMonoTagStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Bold,
    letterSpacing = 0.8.sp
)

internal val ZzzPanelInk = ZzzSurface

internal val isZzzTheme: Boolean
    @Composable get() = LocalAppThemeStyle.current == AppThemeStyle.ZENLESS

/** 原创绝区零「邦布电子眼小电视」矢量徽标。 */
@Composable
internal fun ZzzBangbooIcon(
    modifier: Modifier = Modifier,
    eyeColor: Color = ZzzAcidGreen
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = (w * 0.08f).coerceAtLeast(1.5.dp.toPx())

        // 兔耳双天线
        drawLine(
            color = ZzzBorderBright,
            start = Offset(w * 0.36f, h * 0.25f),
            end = Offset(w * 0.24f, h * 0.06f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = ZzzBorderBright,
            start = Offset(w * 0.64f, h * 0.25f),
            end = Offset(w * 0.76f, h * 0.06f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawCircle(eyeColor, radius = stroke * 0.7f, center = Offset(w * 0.24f, h * 0.06f))
        drawCircle(ZzzSignalOrange, radius = stroke * 0.7f, center = Offset(w * 0.76f, h * 0.06f))

        // 小电视机壳
        val bodyTop = h * 0.24f
        val bodyH = h * 0.70f
        val bodyW = w * 0.88f
        val bodyLeft = (w - bodyW) / 2f
        val radius = CornerRadius(w * 0.20f, w * 0.20f)
        drawRoundRect(
            color = ZzzCrtScreen,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = radius
        )
        drawRoundRect(
            color = ZzzBorderBright,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = radius,
            style = Stroke(width = stroke * 0.85f)
        )

        // 两只发光 ^ ^ 电子眼
        val eyeStroke = stroke * 1.05f
        val eyeY = bodyTop + bodyH * 0.56f
        val eyePeak = bodyTop + bodyH * 0.38f
        val leftEyePath = Path().apply {
            moveTo(bodyLeft + bodyW * 0.20f, eyeY)
            lineTo(bodyLeft + bodyW * 0.31f, eyePeak)
            lineTo(bodyLeft + bodyW * 0.42f, eyeY)
        }
        val rightEyePath = Path().apply {
            moveTo(bodyLeft + bodyW * 0.58f, eyeY)
            lineTo(bodyLeft + bodyW * 0.69f, eyePeak)
            lineTo(bodyLeft + bodyW * 0.80f, eyeY)
        }
        drawPath(
            leftEyePath,
            color = eyeColor,
            style = Stroke(width = eyeStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            rightEyePath,
            color = eyeColor,
            style = Stroke(width = eyeStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** 带实时呼吸指示灯的录像带状态胶囊。 */
@Composable
internal fun ZzzRecPill(
    label: String = "REC",
    dotColor: Color = ZzzSignalOrange,
    modifier: Modifier = Modifier
) {
    val pulse = rememberZzzPulseAlpha()
    Row(
        modifier = modifier
            .clip(ZzzPillShape)
            .background(ZzzCrtScreen)
            .border(1.dp, ZzzBorderMetal, ZzzPillShape)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            Modifier
                .size(6.dp)
                .background(dotColor.copy(alpha = pulse), CircleShape)
        )
        Text(
            text = label,
            style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
            color = ZzzInkWhite
        )
    }
}

/** 绝区零 CRT 空信号终端态（非 ZZZ 主题保持简洁居中文字）。 */
@Composable
internal fun ZzzEmptyState(
    text: String,
    modifier: Modifier = Modifier
) {
    if (!isZzzTheme) {
        Text(
            text = text,
            modifier = modifier.fillMaxWidth().padding(24.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .zzzHardShadow(ZzzPanelShape, 3.dp)
            .clip(ZzzPanelShape)
            .background(ZzzCrtScreen)
            .zzzCrtScanlines()
            .zzzHardwareBorder(ZzzPanelShape)
            .zzzViewfinderCorners(color = ZzzBorderBright)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ZzzBangbooIcon(modifier = Modifier.size(44.dp))
        Box(
            modifier = Modifier
                .clip(ZzzPillShape)
                .background(ZzzSurfaceHigh)
                .border(1.dp, ZzzBorderMetal, ZzzPillShape)
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(
                text = "NO SIGNAL // 空信号",
                style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                color = ZzzAcidGreen
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = ZzzInkMuted,
            textAlign = TextAlign.Center
        )
    }
}

/** 绝区零招牌内凹胶囊分段滑轨（流动斜纹荧绿滑块）。 */
@Composable
internal fun <T> ZzzSegmentedRail(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val stripePhase = rememberZzzStripePhase()
    Row(
        modifier = modifier
            .clip(ZzzPillShape)
            .background(ZzzCrtScreen)
            .zzzHardwareBorder(
                shape = ZzzPillShape,
                outerColor = ZzzBorderHard,
                innerColor = ZzzBorderMetal,
                outerWidth = 2.dp,
                innerWidth = 1.dp
            )
            .selectableGroup()
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(ZzzPillShape)
                    .then(
                        if (active) {
                            Modifier
                                .background(ZzzAcidGreen)
                                .zzzDiagonalStripes(
                                    stripeColor = ZzzAcidGreenStripe,
                                    spacing = 10.dp,
                                    strokeWidth = 4.dp,
                                    phase = stripePhase
                                )
                                .border(1.5.dp, ZzzBorderHard, ZzzPillShape)
                        } else {
                            Modifier
                        }
                    )
                    .selectable(selected = active, role = Role.Tab, onClick = { onSelect(value) })
                    .heightIn(min = 40.dp)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (active) {
                    Box(Modifier.size(5.dp).background(ZzzBorderHard, CircleShape))
                }
                Text(
                    text = label,
                    style = if (active) {
                        ZzzItalicDisplayStyle.copy(fontSize = 14.sp)
                    } else {
                        ZzzDisplayStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    },
                    color = if (active) ZzzBorderHard else ZzzInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LedgerTopBar(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    if (!isZzzTheme) {
        TopAppBar(
            title = { Text(title) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                }
            },
            actions = actions
        )
        return
    }

    Column(
        Modifier
            .fillMaxWidth()
            .background(ZzzBgDeep)
            .zzzDiagonalStripes(
                stripeColor = Color.White.copy(alpha = 0.025f),
                spacing = 14.dp,
                strokeWidth = 5.dp
            )
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZzzCircleIconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = ZzzInkWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "//",
                        style = ZzzItalicDisplayStyle.copy(fontSize = 18.sp),
                        color = ZzzAcidGreen
                    )
                    Text(
                        text = title,
                        style = ZzzItalicDisplayStyle.copy(fontSize = 23.sp, shadow = ZzzTitleShadow),
                        color = ZzzInkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = ZzzMonoTagStyle.copy(fontSize = 9.sp),
                        color = ZzzInkMuted,
                        maxLines = 1
                    )
                }
            }
            actions()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(ZzzBorderMuted)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    Modifier
                        .width(48.dp)
                        .height(2.dp)
                        .background(ZzzAcidGreen)
                )
                Box(
                    Modifier
                        .width(16.dp)
                        .height(2.dp)
                        .background(ZzzSignalOrange)
                )
            }
        }
    }
}

@Composable
internal fun ZzzCircleIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.size(38.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
                .background(ZzzSurfaceHigh)
                .zzzHardwareBorder(
                    shape = CircleShape,
                    outerColor = if (highlighted) ZzzAcidGreen else ZzzBorderHard,
                    innerColor = if (highlighted) ZzzAcidGreen.copy(alpha = 0.5f) else ZzzBorderMetal,
                    outerWidth = 2.dp,
                    innerWidth = 1.2.dp
                )
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
        if (highlighted) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(8.dp)
                    .background(ZzzSignalOrange, CircleShape)
                    .border(1.5.dp, ZzzBorderHard, CircleShape)
            )
        }
    }
}

@Composable
internal fun ZzzTopBarActionChip(
    text: String,
    onClick: () -> Unit,
    accent: Boolean = false
) {
    val border = if (accent) ZzzAcidGreen.copy(alpha = 0.78f) else ZzzBorderMetal
    val textColor = if (accent) ZzzAcidGreen else ZzzInkWhite
    Box(
        modifier = Modifier
            .clip(ZzzPillShape)
            .background(ZzzCrtScreen)
            .border(1.5.dp, border, ZzzPillShape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 34.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = ZzzItalicDisplayStyle.copy(fontSize = 13.sp),
            color = textColor
        )
    }
}

@Composable
internal fun ZzzMonthPill(
    text: String,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = IconButtonDefaults.iconButtonColors(
        contentColor = ZzzAcidGreen,
        disabledContentColor = ZzzInkMuted.copy(alpha = 0.35f)
    )
    Row(
        modifier = modifier
            .widthIn(min = 160.dp, max = 230.dp)
            .clip(ZzzPillShape)
            .background(ZzzCrtScreen)
            .zzzHardwareBorder(
                shape = ZzzPillShape,
                outerColor = ZzzBorderHard,
                innerColor = ZzzBorderMetal,
                outerWidth = 1.5.dp,
                innerWidth = 1.dp
            )
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPrevious,
            colors = colors,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(ZzzSurfaceHigh)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "上个月",
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = ZzzItalicDisplayStyle.copy(fontSize = 13.sp, fontFeatureSettings = "tnum"),
            textAlign = TextAlign.Center,
            color = ZzzInkWhite
        )
        IconButton(
            onClick = onNext,
            enabled = canGoNext,
            colors = colors,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(ZzzSurfaceHigh)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "下个月",
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun LedgerSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleSmall,
    color: Color = LocalContentColor.current,
    accentColor: Color = ZzzAcidGreen
) {
    if (!isZzzTheme) {
        Text(text, modifier = modifier, style = style, color = color)
        return
    }

    Row(
        modifier = modifier.semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .width(4.dp)
                .height(16.dp)
                .background(accentColor, RoundedCornerShape(2.dp))
        )
        Text(
            text = text,
            style = ZzzItalicDisplayStyle.copy(fontSize = 16.sp, shadow = ZzzTitleShadow),
            color = ZzzInkWhite
        )
    }
}

@Composable
internal fun LedgerPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!isZzzTheme) {
        Card(modifier = modifier, content = content)
        return
    }

    Column(
        modifier = modifier
            .zzzHardShadow(ZzzPanelShape, 3.dp)
            .clip(ZzzPanelShape)
            .background(ZzzSurface)
            .zzzDiagonalStripes(
                stripeColor = Color.White.copy(alpha = 0.045f),
                spacing = 10.dp,
                strokeWidth = 3.dp,
                maxHeight = 14.dp
            )
            .drawBehind {
                // 右上角 3 颗微型终端状态灯点
                val r = 2.dp.toPx()
                val gap = 7.dp.toPx()
                val y = 7.dp.toPx()
                val baseRight = size.width - 12.dp.toPx()
                drawCircle(ZzzBorderBright, r, Offset(baseRight - gap * 2f, y))
                drawCircle(ZzzSignalOrange, r, Offset(baseRight - gap, y))
                drawCircle(ZzzAcidGreen, r, Offset(baseRight, y))
            }
            .zzzHardwareBorder(
                shape = ZzzPanelShape,
                outerColor = ZzzBorderHard,
                innerColor = ZzzBorderMetal
            )
            .padding(top = 4.dp, bottom = 3.dp),
        content = content
    )
}

@Composable
internal fun LedgerActionBar(content: @Composable () -> Unit) {
    if (isZzzTheme) {
        Column(Modifier.fillMaxWidth().background(ZzzSurface)) {
            HorizontalDivider(color = ZzzBorderMetal, thickness = 1.dp)
            content()
        }
    } else {
        Surface(tonalElevation = 3.dp, content = content)
    }
}

@Composable
internal fun LedgerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    if (isZzzTheme) {
        ZzzPressButton(modifier = modifier, enabled = enabled, onClick = onClick, content = content)
    } else {
        Button(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
    }
}

@Composable
internal fun LedgerOutlineButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = ZzzBorderMetal,
    content: @Composable RowScope.() -> Unit
) {
    if (!isZzzTheme) {
        OutlinedButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
        return
    }

    val ink = if (enabled) ZzzInkWhite else ZzzInkMuted
    Row(
        modifier = modifier
            .clip(ZzzPillShape)
            .background(ZzzSurfaceHigh)
            .border(1.5.dp, if (enabled) borderColor else ZzzBorderMuted, ZzzPillShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides ink) {
            ProvideTextStyle(ZzzItalicDisplayStyle.copy(fontSize = 15.sp)) { content() }
        }
    }
}

@Composable
internal fun ZzzPressButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "zzz press scale"
    )
    val stripePhase = rememberZzzStripePhase()
    val fill = if (enabled) ZzzAcidGreen else ZzzSurfaceHigh
    val ink = if (enabled) ZzzBorderHard else ZzzInkMuted
    val outerBorder = if (enabled) ZzzBorderBright else ZzzBorderMuted

    // 双层重型胶囊按钮：外黑硬件壳 + 亮金属内环 + 流动斜纹荧绿大胶囊
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .zzzHardShadow(ZzzPillShape, 3.dp)
            .clip(ZzzPillShape)
            .background(ZzzBorderHard, ZzzPillShape)
            .border(1.5.dp, outerBorder, ZzzPillShape)
            .clickable(
                interactionSource = interactions,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(3.dp),
        propagateMinConstraints = true
    ) {
        Row(
            modifier = Modifier
                .clip(ZzzPillShape)
                .background(fill)
                .then(
                    if (enabled) {
                        Modifier.zzzDiagonalStripes(
                            stripeColor = ZzzAcidGreenStripe,
                            spacing = 12.dp,
                            strokeWidth = 5.dp,
                            phase = stripePhase
                        )
                    } else {
                        Modifier
                    }
                )
                .border(1.dp, if (enabled) ZzzBorderHard else ZzzBorderMuted, ZzzPillShape)
                .heightIn(min = (minHeight - 6.dp).coerceAtLeast(40.dp))
                .padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides ink) {
                ProvideTextStyle(ZzzItalicDisplayStyle.copy(fontSize = 17.sp)) { content() }
            }
        }
    }
}

@Composable
internal fun LedgerChip(selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit) {
    if (!isZzzTheme) {
        FilterChip(selected = selected, onClick = onClick, label = label)
        return
    }
    val stripePhase = if (selected) rememberZzzStripePhase() else 0f
    val ink = if (selected) ZzzBorderHard else ZzzInkWhite
    Row(
        modifier = Modifier
            .clip(ZzzPillShape)
            .background(if (selected) ZzzAcidGreen else ZzzCrtScreen)
            .then(
                if (selected) {
                    Modifier.zzzDiagonalStripes(
                        stripeColor = ZzzAcidGreenStripe,
                        spacing = 10.dp,
                        strokeWidth = 4.dp,
                        phase = stripePhase
                    )
                } else {
                    Modifier
                }
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) ZzzBorderHard else ZzzBorderMetal,
                shape = ZzzPillShape
            )
            .selectable(selected = selected, role = Role.Button, onClick = onClick)
            .heightIn(min = 42.dp)
            .padding(horizontal = 15.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(5.dp)
                .background(if (selected) ZzzBorderHard else ZzzBorderBright, CircleShape)
        )
        CompositionLocalProvider(LocalContentColor provides ink) {
            ProvideTextStyle(
                if (selected) ZzzItalicDisplayStyle.copy(fontSize = 14.sp)
                else ZzzDisplayStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                label
            )
        }
    }
}

/** 绝区零喧响值/电量斜切刻度能量槽。 */
@Composable
internal fun ZzzProgressBar(
    progress: Float,
    over: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    val stripePhase = rememberZzzStripePhase(2200)
    Box(
        modifier = modifier
            .height(height)
            .clip(ZzzPillShape)
            .background(ZzzCrtScreen)
            .border(1.5.dp, ZzzBorderMetal, ZzzPillShape)
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(ZzzPillShape)
                .drawWithContent {
                    drawContent()
                    // 9 道 60° 斜切黑缝刻度线，将能量条切成 10 格
                    val cutWidth = 2.dp.toPx()
                    val slant = size.height * 0.45f
                    for (segment in 1..9) {
                        val x = size.width * (segment / 10f)
                        drawLine(
                            color = ZzzCrtScreen,
                            start = Offset(x - slant * 0.5f, size.height),
                            end = Offset(x + slant * 0.5f, 0f),
                            strokeWidth = cutWidth
                        )
                    }
                }
        ) {
            if (clamped > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clamped)
                        .fillMaxHeight()
                        .clip(ZzzPillShape)
                        .then(
                            if (over) {
                                Modifier.zzzHazardBar(
                                    primary = ZzzAlertRed,
                                    secondary = ZzzBorderHard,
                                    stripeWidth = 6.dp,
                                    phase = stripePhase
                                )
                            } else {
                                Modifier
                                    .background(ZzzAcidGreen)
                                    .zzzDiagonalStripes(
                                        stripeColor = ZzzAcidGreenStripe,
                                        spacing = 10.dp,
                                        strokeWidth = 4.dp,
                                        phase = stripePhase
                                    )
                            }
                        )
                )
            }
        }
    }
}

@Composable
internal fun LedgerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val zzz = isZzzTheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        trailingIcon = trailingIcon,
        shape = if (zzz) ZzzInputShape else OutlinedTextFieldDefaults.shape,
        colors = if (zzz) {
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ZzzCrtScreen,
                unfocusedContainerColor = ZzzRecessed,
                focusedBorderColor = ZzzAcidGreen,
                unfocusedBorderColor = ZzzBorderMetal,
                cursorColor = ZzzAcidGreen,
                focusedLabelColor = ZzzAcidGreen,
                unfocusedLabelColor = ZzzInkMuted,
                focusedTextColor = ZzzInkWhite,
                unfocusedTextColor = ZzzInkWhite
            )
        } else {
            OutlinedTextFieldDefaults.colors()
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LedgerDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    destructive: Boolean = false
) {
    if (!isZzzTheme) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            title = { Text(title) },
            text = text,
            confirmButton = confirmButton,
            dismissButton = dismissButton
        )
        return
    }

    val phase = rememberZzzStripePhase(2200)
    val pulse = rememberZzzPulseAlpha()

    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .zzzHardShadow(ZzzPanelShape, 4.dp)
                .clip(ZzzPanelShape)
                .background(ZzzSurface)
                .zzzHardwareBorder(
                    shape = ZzzPanelShape,
                    outerColor = ZzzBorderHard,
                    innerColor = if (destructive) ZzzSignalOrange.copy(alpha = 0.7f) else ZzzBorderMetal,
                    outerWidth = 2.5.dp,
                    innerWidth = 1.2.dp
                )
        ) {
            if (destructive) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .zzzHazardBar(
                            primary = ZzzSignalOrange,
                            secondary = ZzzBorderHard,
                            stripeWidth = 8.dp,
                            phase = phase
                        )
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZzzSurfaceHigh)
                    .zzzDiagonalStripes(
                        stripeColor = Color.White.copy(alpha = 0.05f),
                        spacing = 10.dp,
                        strokeWidth = 3.dp
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (destructive) {
                    Box(
                        modifier = Modifier
                            .clip(ZzzPillShape)
                            .background(ZzzBorderHard)
                            .border(1.dp, ZzzSignalOrange, ZzzPillShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "WARN",
                            style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                            color = ZzzSignalOrange
                        )
                    }
                } else {
                    Box(
                        Modifier
                            .size(8.dp)
                            .background(ZzzAcidGreen.copy(alpha = pulse), CircleShape)
                    )
                }
                Text(
                    text = title,
                    style = ZzzItalicDisplayStyle.copy(fontSize = 18.sp, shadow = ZzzTitleShadow),
                    color = ZzzInkWhite,
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(color = ZzzBorderMetal, thickness = 1.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CompositionLocalProvider(LocalContentColor provides ZzzInkWhite) {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium, text)
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dismissButton()
                    confirmButton()
                }
            }
        }
    }
}
