package com.zhanglv.expense.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzAlertRed
import com.zhanglv.expense.ui.home.ZzzBgDeep
import com.zhanglv.expense.ui.home.ZzzBorderHard
import com.zhanglv.expense.ui.home.ZzzBorderMetal
import com.zhanglv.expense.ui.home.ZzzBorderMuted
import com.zhanglv.expense.ui.home.ZzzInkMuted
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.ZzzInputShape
import com.zhanglv.expense.ui.home.ZzzPanelShape
import com.zhanglv.expense.ui.home.ZzzPillShape
import com.zhanglv.expense.ui.home.ZzzRecessed
import com.zhanglv.expense.ui.home.ZzzSignalOrange
import com.zhanglv.expense.ui.home.ZzzSurface
import com.zhanglv.expense.ui.home.ZzzSurfaceHigh
import com.zhanglv.expense.ui.home.zzzDiagonalStripes
import com.zhanglv.expense.ui.home.zzzHardwareBorder

private val ZzzDisplayFontFamily = FontFamily.SansSerif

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LedgerTopBar(
    title: String,
    onBack: () -> Unit,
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
            Row(
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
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
                    style = ZzzItalicDisplayStyle.copy(fontSize = 23.sp),
                    color = ZzzInkWhite
                )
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
    val borderColor = if (highlighted) ZzzAcidGreen else ZzzBorderMetal
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(ZzzSurfaceHigh)
            .border(1.5.dp, borderColor, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
internal fun ZzzTopBarActionChip(
    text: String,
    onClick: () -> Unit,
    accent: Boolean = false
) {
    val border = if (accent) ZzzAcidGreen.copy(alpha = 0.72f) else ZzzBorderMetal
    val textColor = if (accent) ZzzAcidGreen else ZzzInkWhite
    Box(
        modifier = Modifier
            .clip(ZzzPillShape)
            .background(ZzzSurfaceHigh)
            .border(1.dp, border, ZzzPillShape)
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
            .background(ZzzRecessed)
            .border(1.dp, ZzzBorderMetal, ZzzPillShape)
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious, colors = colors, modifier = Modifier.size(34.dp)) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上个月")
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = ZzzItalicDisplayStyle.copy(fontSize = 14.sp, fontFeatureSettings = "tnum"),
            textAlign = TextAlign.Center,
            color = ZzzInkWhite
        )
        IconButton(
            onClick = onNext,
            enabled = canGoNext,
            colors = colors,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下个月")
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
            style = ZzzItalicDisplayStyle.copy(fontSize = 16.sp),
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
            .clip(ZzzPanelShape)
            .background(ZzzSurface)
            .zzzDiagonalStripes(
                stripeColor = Color.White.copy(alpha = 0.045f),
                spacing = 10.dp,
                strokeWidth = 3.dp,
                maxHeight = 12.dp
            )
            .zzzHardwareBorder(
                shape = ZzzPanelShape,
                outerColor = ZzzBorderHard,
                innerColor = ZzzBorderMetal
            )
            .padding(top = 3.dp, bottom = 3.dp),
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
        targetValue = if (enabled && pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "zzz press scale"
    )
    val fill = if (enabled) ZzzAcidGreen else ZzzSurfaceHigh
    val ink = if (enabled) ZzzBorderHard else ZzzInkMuted
    val outerBorder = if (enabled) ZzzBorderMetal else ZzzBorderMuted

    // 双层重型胶囊按钮：外层深黑硬件壳 + 内嵌高饱和高亮胶囊
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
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
                            stripeColor = Color.Black.copy(alpha = 0.07f),
                            spacing = 12.dp,
                            strokeWidth = 3.dp
                        )
                    } else {
                        Modifier
                    }
                )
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
    val ink = if (selected) ZzzBorderHard else ZzzInkWhite
    Row(
        modifier = Modifier
            .clip(ZzzPillShape)
            .background(if (selected) ZzzAcidGreen else ZzzRecessed)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) ZzzBorderHard else ZzzBorderMetal,
                shape = ZzzPillShape
            )
            .selectable(selected = selected, role = Role.Button, onClick = onClick)
            .heightIn(min = 42.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selected) {
            Box(
                Modifier
                    .size(5.dp)
                    .background(ZzzBorderHard, CircleShape)
            )
        }
        CompositionLocalProvider(LocalContentColor provides ink) {
            ProvideTextStyle(
                if (selected) ZzzItalicDisplayStyle.copy(fontSize = 14.sp)
                else ZzzDisplayStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                label
            )
        }
    }
}

@Composable
internal fun ZzzProgressBar(
    progress: Float,
    over: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    val fill = if (over) ZzzAlertRed else ZzzAcidGreen
    Box(
        modifier = modifier
            .height(height)
            .clip(ZzzPillShape)
            .background(ZzzRecessed)
            .border(1.dp, ZzzBorderMetal, ZzzPillShape)
            .padding(1.5.dp)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(ZzzPillShape)
                    .background(fill)
                    .zzzDiagonalStripes(
                        stripeColor = Color.Black.copy(alpha = 0.18f),
                        spacing = 8.dp,
                        strokeWidth = 2.5.dp
                    )
            )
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
                focusedContainerColor = ZzzRecessed,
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
    dismissButton: @Composable () -> Unit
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

    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ZzzPanelShape)
                .background(ZzzSurface)
                .zzzHardwareBorder(
                    shape = ZzzPanelShape,
                    outerColor = ZzzBorderHard,
                    innerColor = ZzzBorderMetal
                )
        ) {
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
                Box(
                    Modifier
                        .size(8.dp)
                        .background(ZzzSignalOrange, CircleShape)
                )
                Text(
                    text = title,
                    style = ZzzItalicDisplayStyle.copy(fontSize = 18.sp),
                    color = ZzzInkWhite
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
