package com.zhanglv.expense.ui.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zhanglv.expense.ui.theme.AmountTextStyle
import com.zhanglv.expense.ui.theme.ChipStyle
import com.zhanglv.expense.ui.theme.HeaderStyle
import com.zhanglv.expense.ui.theme.LocalThemeMetrics
import com.zhanglv.expense.ui.theme.LocalThemePalette
import com.zhanglv.expense.ui.theme.buttonShapeFor
import com.zhanglv.expense.ui.theme.cardShapeFor

/** 图表取色：按当前风格的主色与语义色派生，不使用硬编码颜色。 */
@Composable
fun themeChartColors(): List<Color> = LocalThemePalette.current.chartColors

/**
 * 统一页面骨架：页头（标题 / 返回 / 操作）+ 内容区。
 * 页头是否带细分隔线由风格决定；容器底色取风格背景。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val palette = LocalThemePalette.current
    val metrics = LocalThemeMetrics.current
    Scaffold(
        modifier = modifier,
        containerColor = palette.background,
        contentColor = palette.onSurface,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        bottomBar = bottomBar,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(title, style = MaterialTheme.typography.titleMedium) },
                    navigationIcon = {
                        if (onBack != null) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                            }
                        }
                    },
                    actions = actions,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = palette.background,
                        titleContentColor = palette.onSurface,
                        navigationIconContentColor = palette.onSurface,
                        actionIconContentColor = palette.onSurface
                    )
                )
                if (metrics.headerDivider) {
                    HorizontalDivider(color = palette.outlineVariant)
                }
            }
        },
        content = content
    )
}

/** 页头文字操作。 */
@Composable
fun HeaderAction(text: String, onClick: () -> Unit) {
    val palette = LocalThemePalette.current
    TextButton(onClick = onClick) {
        Text(text = text, color = palette.onSurface, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * 主操作按钮：形状、描边、高度与按下反馈随风格变化。
 * 斜切只作用于底板，文字基线与热区保持水平；热区不小于 48 dp。
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val palette = LocalThemePalette.current
    val metrics = LocalThemeMetrics.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = buttonShapeFor(metrics)
    val scale = if (pressed && metrics.pressScale < 1f) metrics.pressScale else 1f
    val container = when {
        !enabled -> lerp(palette.primary, palette.surface, 0.6f)
        pressed -> palette.primaryPressed
        else -> palette.primary
    }
    val contentColor = if (enabled) palette.onPrimary else palette.onSurfaceVariant

    Box(
        modifier = modifier
            .heightIn(min = metrics.buttonHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(container)
            .then(
                if (metrics.buttonBorder > 0.dp) {
                    Modifier.border(metrics.buttonBorder, palette.outline, shape)
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = metrics.contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            leadingIcon?.invoke()
            Text(text = text, color = contentColor, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** 次操作按钮：表面底 + 细描边 + 清晰动词。 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textColor: Color? = null
) {
    val palette = LocalThemePalette.current
    val metrics = LocalThemeMetrics.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = buttonShapeFor(metrics)

    Box(
        modifier = modifier
            .heightIn(min = metrics.buttonHeight)
            .clip(shape)
            .background(if (pressed) palette.surfaceVariant else palette.surface)
            .border(metrics.borderWidth, palette.outline, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = metrics.contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor ?: palette.onSurface,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/** 筛选与页签：贴纸反色 / 侧边条 + 勾 / 短弧节点 / 下划线 / 书签边，随风格变化。 */
@Composable
fun ThemeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalThemePalette.current
    val metrics = LocalThemeMetrics.current
    val shape = RoundedCornerShape(metrics.chipRadius)
    val interactionSource = remember { MutableInteractionSource() }

    when (metrics.chipStyle) {
        // 下划线宽度必须与芯片一致：用 IntrinsicSize.Max 取文本单行宽度，避免撑满整行或按字换行。
        ChipStyle.STICKER -> Column(modifier = modifier.width(IntrinsicSize.Max)) {
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (selected) palette.primary else Color.Transparent)
                    .border(metrics.borderWidth, palette.outline, shape)
                    .clickable(interactionSource, null, onClick = onClick)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = text,
                    color = if (selected) palette.onPrimary else palette.onSurface,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .height(2.dp)
                        .fillMaxWidth()
                        .background(palette.primary)
                )
            }
        }

        ChipStyle.SIDE_BAR -> Row(
            modifier = modifier
                .clip(shape)
                .background(if (selected) palette.primaryContainer else Color.Transparent)
                .border(
                    width = 1.dp,
                    color = if (selected) palette.primary else palette.outlineVariant,
                    shape = shape
                )
                .clickable(interactionSource, null, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .background(if (selected) palette.primary else Color.Transparent)
            )
            Text(
                text = text,
                color = if (selected) palette.onSurface else palette.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        ChipStyle.ARC_NODE -> Column(modifier = modifier) {
            Row(
                modifier = Modifier
                    .clip(shape)
                    .border(1.dp, if (selected) palette.primary else palette.outlineVariant, shape)
                    .clickable(interactionSource, null, onClick = onClick)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = text,
                    color = if (selected) palette.primary else palette.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(palette.primary, CircleShape)
                    )
                }
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp, start = 12.dp)
                        .width(20.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(palette.primary)
                )
            }
        }

        ChipStyle.UNDERLINE -> Column(modifier = modifier.width(IntrinsicSize.Max)) {
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (selected) palette.surface else palette.surfaceVariant)
                    .clickable(interactionSource, null, onClick = onClick)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = text,
                    color = if (selected) palette.onSurface else palette.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .height(2.dp)
                        .fillMaxWidth()
                        .background(palette.primary)
                )
            }
        }

        ChipStyle.BOOKMARK -> Row(
            modifier = modifier
                .clip(shape)
                .background(if (selected) palette.surface else Color.Transparent)
                .border(
                    width = 1.dp,
                    color = if (selected) palette.primary else palette.outlineVariant,
                    shape = shape
                )
                .clickable(interactionSource, null, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(18.dp)
                        .background(palette.primary)
                )
            }
            Text(
                text = text,
                color = if (selected) palette.primary else palette.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/** 内容表面卡片：圆角或单切角由风格决定。 */
@Composable
fun SurfaceCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalThemePalette.current
    val metrics = LocalThemeMetrics.current
    val shape = cardShapeFor(metrics)
    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.surface)
            .border(1.dp, palette.outlineVariant, shape)
            .padding(contentPadding ?: metrics.contentPadding),
        content = content
    )
}

/** 指标卡：标签 + 数值，数值列宽稳定。 */
@Composable
fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null,
    footnote: String? = null
) {
    val palette = LocalThemePalette.current
    SurfaceCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.merge(AmountTextStyle),
                color = valueColor ?: palette.onSurface,
                maxLines = 1
            )
            if (footnote != null) {
                Text(
                    text = footnote,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onSurfaceVariant
                )
            }
        }
    }
}

/** 金额文本：等宽数字、右对齐、列宽稳定。 */
@Composable
fun AmountText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge
) {
    Text(
        text = text,
        color = color,
        style = style.merge(AmountTextStyle),
        textAlign = TextAlign.End,
        maxLines = 1,
        modifier = modifier
    )
}

/** 分组头（按天分组 / 章节标题）：色块、细线、刻度、雾面或章节标题，随风格变化。 */
@Composable
fun DayHeader(
    label: String,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    val palette = LocalThemePalette.current
    val metrics = LocalThemeMetrics.current
    val style = metrics.headerStyle
    val labelStyle = when (style) {
        HeaderStyle.BLOCK, HeaderStyle.CHAPTER -> MaterialTheme.typography.titleSmall
        else -> MaterialTheme.typography.labelLarge
    }
    val background = when (style) {
        HeaderStyle.BLOCK, HeaderStyle.MIST -> palette.surfaceVariant
        HeaderStyle.TICK -> palette.surface
        HeaderStyle.RULE, HeaderStyle.CHAPTER -> Color.Transparent
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (style == HeaderStyle.RULE) {
            HorizontalDivider(color = palette.outlineVariant)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(background)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (style) {
                    HeaderStyle.TICK -> Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(14.dp)
                            .background(palette.primary)
                    )

                    HeaderStyle.MIST -> Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(palette.primary, CircleShape)
                    )

                    else -> Unit
                }
                Text(text = label, style = labelStyle, color = palette.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), content = trailing)
        }
        if (style == HeaderStyle.CHAPTER) {
            HorizontalDivider(color = palette.outlineVariant)
        }
    }
}

/** 空状态：一句说明 + 可选新增入口。 */
@Composable
fun EmptyState(
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val palette = LocalThemePalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            PrimaryButton(text = actionLabel, onClick = onAction)
        }
    }
}

/** 输入框：不透明表面底、标签上置、聚焦用主操作色、错误用错误前景。 */
@Composable
fun ThemeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val palette = LocalThemePalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = minLines,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = palette.surface,
            unfocusedContainerColor = palette.surface,
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.outline,
            focusedLabelColor = palette.primary,
            unfocusedLabelColor = palette.onSurfaceVariant,
            cursorColor = palette.primary,
            focusedTextColor = palette.onSurface,
            unfocusedTextColor = palette.onSurface,
            focusedPlaceholderColor = palette.onSurfaceVariant,
            unfocusedPlaceholderColor = palette.onSurfaceVariant
        )
    )
}

/** 确认面板：危险操作与取消在颜色、顺序与语义上保持明确。 */
@Composable
fun ThemeAlertDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "取消",
    confirmColor: Color? = null,
    extra: @Composable ColumnScope.() -> Unit = {}
) {
    val palette = LocalThemePalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.onSurface,
        textContentColor = palette.onSurfaceVariant,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text)
                extra()
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = confirmColor ?: palette.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel, color = palette.onSurfaceVariant)
            }
        }
    )
}

/** 进度条：高度与圆角随风格统一，超支时由调用方传入错误色。 */
@Composable
fun ThemeProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalThemePalette.current
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        color = color,
        trackColor = palette.surfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
    )
}
