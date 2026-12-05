package com.zhanglv.expense.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzAddButtonShape
import com.zhanglv.expense.ui.home.ZzzInfoPanelShape
import com.zhanglv.expense.ui.home.ZzzStickerShape
import com.zhanglv.expense.ui.home.ZzzTabStickerShape
import com.zhanglv.expense.ui.home.zzzHardShadow

// Replace with FontFamily(Font(R.font.zzz_display)) once the display font is bundled.
private val ZzzDisplayFontFamily = FontFamily.SansSerif

internal val ZzzDisplayStyle = TextStyle(
    fontFamily = ZzzDisplayFontFamily,
    fontWeight = FontWeight.Black,
    lineHeight = 1.12.em,
    textGeometricTransform = TextGeometricTransform(scaleX = 0.91f)
)

internal val ZzzPanelInk = Color(0xFF100F11)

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
        Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Box(
                    Modifier.size(36.dp).background(ZzzAcidGreen, ZzzTabStickerShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.Black)
                }
            }
            Text(
                title,
                modifier = Modifier.weight(1f).padding(vertical = 5.dp)
                    .graphicsLayer { rotationZ = -3f }
                    .semantics { heading() },
                style = ZzzDisplayStyle.copy(fontSize = 27.sp),
                color = Color.White
            )
            actions()
        }
        HorizontalDivider(color = ZzzAcidGreen, thickness = 2.dp)
    }
}

@Composable
internal fun LedgerSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleSmall,
    color: Color = LocalContentColor.current
) {
    if (!isZzzTheme) {
        Text(text, modifier = modifier, style = style, color = color)
        return
    }

    Box(modifier) {
        Text(
            text,
            modifier = Modifier.graphicsLayer { rotationZ = -2f }
                .background(Color.White, ZzzStickerShape)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .semantics { heading() },
            style = ZzzDisplayStyle.copy(fontSize = 17.sp),
            color = Color.Black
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
            .clip(ZzzInfoPanelShape)
            .background(ZzzPanelInk)
            .border(1.dp, Color.White.copy(alpha = 0.28f), ZzzInfoPanelShape)
            .drawBehind {
                val step = 5.dp.toPx()
                for (column in 0..11) {
                    for (row in 0..(11 - column)) {
                        val center = Offset(size.width - (column + 1.5f) * step, (row + 1.5f) * step)
                        drawCircle(Color.White.copy(alpha = 0.09f), 0.7.dp.toPx(), center)
                    }
                }
            }
            .padding(top = 3.dp, bottom = 3.dp),
        content = content
    )
}

@Composable
internal fun LedgerActionBar(content: @Composable () -> Unit) {
    if (isZzzTheme) {
        Column(Modifier.fillMaxWidth().background(ZzzPanelInk)) {
            HorizontalDivider(color = Color.White.copy(alpha = 0.45f))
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
    content: @Composable RowScope.() -> Unit
) {
    if (!isZzzTheme) {
        OutlinedButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
        return
    }

    val ink = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .background(ZzzPanelInk, ZzzStickerShape)
            .border(1.dp, ink, ZzzStickerShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides ink) {
            ProvideTextStyle(ZzzDisplayStyle.copy(fontSize = 15.sp)) { content() }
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
    val travel by animateDpAsState(
        targetValue = if (enabled && pressed) 3.dp else 0.dp,
        animationSpec = if (enabled && pressed) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "zzz press travel"
    )
    val fill = if (enabled) ZzzAcidGreen else MaterialTheme.colorScheme.surfaceVariant
    val ink = if (enabled) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier.padding(end = 4.dp, bottom = 4.dp)
            .zzzHardShadow(ZzzAddButtonShape)
            .clickable(
                interactionSource = interactions,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        propagateMinConstraints = true
    ) {
        Row(
            modifier = Modifier
                .offset {
                    val shift = travel.roundToPx()
                    IntOffset(shift, shift)
                }
                .background(fill, ZzzAddButtonShape)
                .border(2.dp, Color.Black, ZzzAddButtonShape)
                .heightIn(min = minHeight)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides ink) {
                ProvideTextStyle(ZzzDisplayStyle.copy(fontSize = 17.sp)) { content() }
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
    val ink = if (selected) Color.Black else Color.White
    Box(
        modifier = Modifier
            .background(if (selected) ZzzAcidGreen else ZzzPanelInk, ZzzStickerShape)
            .border(1.dp, if (selected) Color.Black else Color.White.copy(alpha = 0.55f), ZzzStickerShape)
            .selectable(selected = selected, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides ink) {
            ProvideTextStyle(ZzzDisplayStyle.copy(fontSize = 14.sp), label)
        }
    }
}

private val ZzzInputShape = CutCornerShape(topEnd = 12.dp, bottomStart = 8.dp)

@Composable
internal fun LedgerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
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
        shape = if (zzz) ZzzInputShape else OutlinedTextFieldDefaults.shape,
        colors = if (zzz) {
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ZzzPanelInk,
                unfocusedContainerColor = ZzzPanelInk,
                focusedBorderColor = ZzzAcidGreen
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
        LedgerPanel(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LedgerSectionLabel(title)
                CompositionLocalProvider(LocalContentColor provides Color.White) {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium, text)
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dismissButton()
                    confirmButton()
                }
            }
        }
    }
}
