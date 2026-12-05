package com.zhanglv.expense.ui.theme.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.zhanglv.expense.ui.theme.AppThemeStyle
import com.zhanglv.expense.ui.theme.LocalDecorEnabled
import com.zhanglv.expense.ui.theme.LocalThemePalette
import com.zhanglv.expense.ui.theme.LocalThemeStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 页头 / 空态装饰层：格线刻线、金色轨道、拼贴网点、声纹、山脊线。
 * 装饰只画在内容底层，正文与表单保持实底；关闭装饰后主任务仍可完成。
 */
@Composable
fun ThemeBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val style = LocalThemeStyle.current
    val palette = LocalThemePalette.current
    val enabled = LocalDecorEnabled.current

    Box(modifier = modifier) {
        if (enabled) {
            Canvas(modifier = Modifier.matchParentSize()) {
                when (style) {
                    AppThemeStyle.ARKNIGHTS -> drawArchiveGrid(palette.outline)
                    AppThemeStyle.STAR_RAIL -> drawOrbitArc(palette.primary)
                    AppThemeStyle.ZENLESS -> drawHalftone(palette.primary)
                    AppThemeStyle.WUTHERING -> drawSoundWaves(palette.outline)
                    AppThemeStyle.GENSHIN -> drawRidges(palette.outline)
                }
            }
        }
        content()
    }
}

/** 工业档案：等距格线 + 右上角坐标刻线。 */
private fun DrawScope.drawArchiveGrid(color: Color) {
    val stroke = 1.dp.toPx()
    val step = 24.dp.toPx()
    var x = 0f
    while (x <= size.width) {
        drawLine(
            color = color.copy(alpha = 0.10f),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = stroke
        )
        x += step
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(
            color = color.copy(alpha = 0.10f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = stroke
        )
        y += step
    }
    val tick = 6.dp.toPx()
    var tx = size.width - 6 * step
    while (tx <= size.width) {
        drawLine(
            color = color.copy(alpha = 0.35f),
            start = Offset(tx, 0f),
            end = Offset(tx, tick),
            strokeWidth = stroke
        )
        tx += step / 2f
    }
}

/** 星际观测：围绕指标的暖金短弧与节点。 */
private fun DrawScope.drawOrbitArc(color: Color) {
    val radius = minOf(size.width, size.height) * 0.95f
    val stroke = 1.5.dp.toPx()
    val topLeft = Offset(size.width - radius, -radius * 0.55f)
    val arcSize = Size(radius * 2f, radius * 2f)
    drawArc(
        color = color.copy(alpha = 0.28f),
        startAngle = 200f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = stroke)
    )
    listOf(205f, 235f, 265f).forEach { angle ->
        val rad = angle / 180f * PI.toFloat()
        val center = Offset(
            x = topLeft.x + radius + radius * cos(rad),
            y = topLeft.y + radius + radius * sin(rad)
        )
        drawCircle(color = color.copy(alpha = 0.45f), radius = 2.dp.toPx(), center = center)
    }
}

/** 街头拼贴：右上角网点，越靠角越大。 */
private fun DrawScope.drawHalftone(color: Color) {
    val step = 10.dp.toPx()
    val maxRadius = 2.5.dp.toPx()
    val columns = (size.width / step).toInt().coerceAtLeast(1)
    val rows = (size.height / step).toInt().coerceAtLeast(1)
    for (row in 0 until rows) {
        for (column in 0 until columns) {
            val x = column * step + step / 2f
            val y = row * step + step / 2f
            val weight = (x / size.width * 0.6f + (1f - y / size.height) * 0.6f - 0.75f)
                .coerceIn(0f, 1f)
            if (weight > 0f) {
                drawCircle(
                    color = color.copy(alpha = 0.22f),
                    radius = maxRadius * weight,
                    center = Offset(x, y)
                )
            }
        }
    }
}

/** 冷雾与声纹：底部细声纹。 */
private fun DrawScope.drawSoundWaves(color: Color) {
    val stroke = 1.dp.toPx()
    val amplitude = 5.dp.toPx()
    val stepX = 4.dp.toPx()
    repeat(3) { index ->
        val path = Path()
        val baseY = size.height - (index + 1) * 8.dp.toPx()
        var x = 0f
        var first = true
        while (x <= size.width) {
            val y = baseY + amplitude * sin(x / size.width * PI * 6f + index).toFloat()
            if (first) {
                path.moveTo(x, y)
                first = false
            } else {
                path.lineTo(x, y)
            }
            x += stepX
        }
        drawPath(
            path = path,
            color = color.copy(alpha = (0.22f - index * 0.05f).coerceAtLeast(0.05f)),
            style = Stroke(width = stroke)
        )
    }
}

/** 旅途手记：页头底部的分层山脊线。 */
private fun DrawScope.drawRidges(color: Color) {
    val stroke = 1.dp.toPx()
    val segments = 6
    repeat(3) { index ->
        val path = Path()
        val baseY = size.height - (index + 1) * 14.dp.toPx()
        path.moveTo(0f, baseY)
        for (segment in 1..segments) {
            val x = size.width / segments * segment
            val delta = if (segment % 2 == 0) 10.dp.toPx() else -4.dp.toPx()
            path.lineTo(x, baseY - delta * (1f - index * 0.25f))
        }
        drawPath(
            path = path,
            color = color.copy(alpha = (0.28f - index * 0.07f).coerceAtLeast(0.05f)),
            style = Stroke(width = stroke)
        )
    }
}
