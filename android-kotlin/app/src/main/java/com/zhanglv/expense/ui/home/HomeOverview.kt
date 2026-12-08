package com.zhanglv.expense.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.zhanglv.expense.R
import com.zhanglv.expense.ui.theme.AppThemeStyle
import com.zhanglv.expense.ui.theme.LocalAppThemeStyle
import com.zhanglv.expense.ui.voice.VoiceMicIcon
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun MonthOverview(
    state: HomeUiState,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onAddRecord: () -> Unit,
    onVoiceRecord: (() -> Unit)? = null
) {
    val theme = LocalAppThemeStyle.current
    val panelColor = theme.surface
    val ink = theme.text
    val inkMuted = theme.mutedText
    val centered = theme == AppThemeStyle.STAR_RAIL || theme == AppThemeStyle.GENSHIN
    val shape = MaterialTheme.shapes.large
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(panelColor)
                .border(1.dp, theme.outline.copy(alpha = 0.68f), shape)
        ) {
            OverviewArtwork(theme, Modifier.matchParentSize())
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
            ) {
                PeriodPicker(
                    text = "${state.year}年${state.month}月",
                    canGoNext = canGoNext,
                    onPrevious = onPrevious,
                    onNext = onNext,
                    color = ink
                )
                Text(
                    "本月结余",
                    modifier = Modifier.padding(top = 12.dp),
                    style = homeTitleStyle(theme, section = true),
                    color = ink
                )
                val balance = state.balanceText.asYuan()
                Text(
                    balance,
                    modifier = Modifier.fillMaxWidth().padding(top = 3.dp, bottom = 15.dp),
                    color = ink,
                    textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                    style = balanceStyle(theme, balance.length)
                )
                HorizontalDivider(color = inkMuted.copy(alpha = 0.47f))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryAmount(
                        "收入", state.incomeText.asYuan(), ink, inkMuted,
                        Modifier.weight(1f), centered
                    )
                    SummaryAmount(
                        "支出", state.expenseText.asYuan(), ink, inkMuted,
                        Modifier.weight(1f), centered
                    )
                }
            }
        }
        val actionShape = if (theme == AppThemeStyle.STAR_RAIL) RoundedCornerShape(50) else MaterialTheme.shapes.medium
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onAddRecord,
                modifier = Modifier.weight(1f).heightIn(min = 53.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.onAccent),
                shape = actionShape
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(
                    "记一笔",
                    modifier = Modifier.padding(start = 6.dp),
                    style = homeTitleStyle(theme, section = true)
                )
            }
            if (onVoiceRecord != null) {
                OutlinedButton(
                    onClick = onVoiceRecord,
                    modifier = Modifier.size(53.dp),
                    shape = actionShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = theme.surface,
                        contentColor = theme.accent
                    ),
                    border = BorderStroke(1.dp, theme.outline),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    VoiceMicIcon(tint = theme.accent, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

@Composable
internal fun PeriodPicker(
    text: String,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    color: Color,
    previousDescription: String = "上个月",
    nextDescription: String = "下个月"
) {
    val theme = LocalAppThemeStyle.current
    val frame = MaterialTheme.shapes.small
    val buttonColors = IconButtonDefaults.iconButtonColors(
        contentColor = color,
        disabledContentColor = color.copy(alpha = 0.40f)
    )
    Row(
        modifier = Modifier.widthIn(max = 272.dp)
            .background(color.copy(alpha = 0.07f), frame)
            .border(1.dp, color.copy(alpha = 0.30f), frame),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious, colors = buttonColors) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = previousDescription)
        }
        Text(
            text, modifier = Modifier.weight(1f), color = color,
            style = homeTitleStyle(theme, section = true),
            textAlign = TextAlign.Center
        )
        IconButton(onClick = onNext, enabled = canGoNext, colors = buttonColors) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = nextDescription)
        }
    }
}

@Composable
private fun SummaryAmount(
    label: String,
    value: String,
    color: Color,
    muted: Color,
    modifier: Modifier,
    centered: Boolean
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = muted)
        Text(
            value, color = color,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

@Composable
internal fun homeTitleStyle(theme: AppThemeStyle, section: Boolean = false): TextStyle {
    val base = if (section) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall
    return base.copy(
        fontFamily = when (theme) {
            AppThemeStyle.STAR_RAIL, AppThemeStyle.GENSHIN -> FontFamily.Serif
            else -> FontFamily.SansSerif
        },
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun balanceStyle(theme: AppThemeStyle, length: Int): TextStyle {
    val base = homeTitleStyle(theme)
    return base.copy(
        fontSize = when {
            length > 18 -> 25.sp
            length > 12 -> 32.sp
            else -> 41.sp
        },
        lineHeight = 1.12.em,
        fontFeatureSettings = "tnum",
        fontFamily = if (theme == AppThemeStyle.ARKNIGHTS) FontFamily.Monospace else base.fontFamily
    )
}

/** UI grouping for the exact decimal strings returned by Money.format. */
internal fun String.asYuan(): String {
    val sign = when (firstOrNull()) {
        '-' -> "−"
        '+' -> "＋"
        else -> ""
    }
    val amount = if (sign.isEmpty()) this else drop(1)
    val integer = amount.substringBefore('.').reversed().chunked(3).joinToString(",").reversed()
    val fraction = amount.substringAfter('.', "00")
    return "${sign}¥$integer.$fraction"
}

@Composable
private fun OverviewArtwork(theme: AppThemeStyle, modifier: Modifier) {
    Box(modifier) {
        when (theme) {
            AppThemeStyle.GENSHIN -> Image(
                painter = painterResource(R.drawable.theme_journal_hills),
                contentDescription = null,
                modifier = Modifier.align(Alignment.TopEnd).fillMaxWidth().heightIn(max = 115.dp),
                contentScale = ContentScale.Crop,
                alpha = 0.35f
            )
            else -> Canvas(Modifier.matchParentSize()) {
                when (theme) {
                    AppThemeStyle.ARKNIGHTS -> drawDossierGrid(theme)
                    AppThemeStyle.STAR_RAIL -> drawObservatory(theme)
                    AppThemeStyle.WUTHERING -> drawMist(theme)
                    else -> Unit
                }
            }
        }
    }
}

private fun DrawScope.drawDossierGrid(theme: AppThemeStyle) {
    val step = 6.dp.toPx()
    repeat(13) { column ->
        repeat(8) { row ->
            val position = Offset(size.width - step * (column + 1), step * (row + 1))
            val alpha = (1f - (column + row) / 22f) * 0.44f
            drawCircle(theme.selection.copy(alpha = alpha), 0.8.dp.toPx(), position)
        }
    }
    drawLine(
        theme.accent.copy(alpha = 0.63f),
        start = Offset(0f, 2.dp.toPx()),
        end = Offset(size.width * 0.23f, 2.dp.toPx()),
        strokeWidth = 2.dp.toPx()
    )
}

private fun DrawScope.drawObservatory(theme: AppThemeStyle) {
    val center = Offset(size.width / 2, size.height * 0.55f)
    val radius = size.width * 0.45f
    drawCircle(theme.accent.copy(alpha = 0.24f), radius, center, style = Stroke(1.dp.toPx()))
    drawCircle(theme.accent.copy(alpha = 0.14f), radius * 0.82f, center, style = Stroke(1.dp.toPx()))
    repeat(15) { index ->
        val angle = Math.PI.toFloat() * (1.08f + index * 0.06f)
        val direction = Offset(cos(angle), sin(angle))
        drawLine(
            theme.accent.copy(alpha = 0.42f),
            center + direction * (radius - 3.dp.toPx()),
            center + direction * (radius - 7.dp.toPx()),
            strokeWidth = 0.7.dp.toPx()
        )
    }
    drawOval(
        theme.accent.copy(alpha = 0.30f),
        topLeft = Offset(size.width * 0.12f, size.height * 0.66f),
        size = Size(size.width * 0.76f, size.height * 0.17f),
        style = Stroke(0.7.dp.toPx())
    )
}

private fun DrawScope.drawMist(theme: AppThemeStyle) {
    repeat(6) { index ->
        val offset = index * 10.dp.toPx()
        val curve = Path().apply {
            moveTo(-8.dp.toPx(), size.height * 0.73f + offset)
            cubicTo(
                size.width * 0.31f, size.height * 0.36f + offset,
                size.width * 0.64f, size.height * 0.93f + offset,
                size.width + 8.dp.toPx(), size.height * 0.35f + offset
            )
        }
        drawPath(curve, theme.selection.copy(alpha = 0.15f - index * 0.014f), style = Stroke(1.dp.toPx()))
    }
}
