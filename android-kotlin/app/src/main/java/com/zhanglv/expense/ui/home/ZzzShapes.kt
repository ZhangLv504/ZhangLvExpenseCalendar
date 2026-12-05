package com.zhanglv.expense.ui.home

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// 绝区零（新艾利都 / 绳网）核心色板
internal val ZzzBgDeep = Color(0xFF0C0C0F)
internal val ZzzSurface = Color(0xFF1A1A1F)
internal val ZzzSurfaceHigh = Color(0xFF24242C)
internal val ZzzRecessed = Color(0xFF111115)

internal val ZzzAcidGreen = Color(0xFFD8FA00)
internal val ZzzSignalOrange = Color(0xFFFF6600)
internal val ZzzAlertRed = Color(0xFFFF453A)

internal val ZzzBorderHard = Color(0xFF000000)
internal val ZzzBorderMetal = Color(0xFF3E3E48)
internal val ZzzBorderMuted = Color(0xFF2B2B33)

internal val ZzzInkWhite = Color(0xFFF6F7F9)
internal val ZzzInkMuted = Color(0xFF9496A1)

internal val ZzzChartPalette = listOf(
    ZzzAcidGreen,
    ZzzSignalOrange,
    Color(0xFF00E5FF),
    ZzzAlertRed,
    Color(0xFFB366FF),
    Color(0xFFFFE600),
    Color(0xFFFF6B9D),
    ZzzInkMuted
)

// 硬件机壳与胶囊几何形状
internal val ZzzPanelShape = RoundedCornerShape(
    topStart = 20.dp,
    topEnd = 20.dp,
    bottomEnd = 20.dp,
    bottomStart = 6.dp
)
internal val ZzzCardShape = RoundedCornerShape(18.dp)
internal val ZzzSlotShape = RoundedCornerShape(14.dp)
internal val ZzzPillShape = RoundedCornerShape(50)
internal val ZzzTagShape = RoundedCornerShape(
    topStart = 10.dp,
    topEnd = 10.dp,
    bottomEnd = 10.dp,
    bottomStart = 3.dp
)
internal val ZzzInputShape = RoundedCornerShape(14.dp)

/** 在边界内绘制 45° 斜向竞速/警戒条纹，可选限制顶部条带高度。 */
internal fun Modifier.zzzDiagonalStripes(
    stripeColor: Color,
    spacing: Dp = 10.dp,
    strokeWidth: Dp = 3.dp,
    maxHeight: Dp? = null
): Modifier = drawBehind {
    val step = spacing.toPx().coerceAtLeast(2f)
    val widthPx = strokeWidth.toPx()
    val clipBottom = maxHeight?.toPx()?.coerceAtMost(size.height) ?: size.height
    clipRect(left = 0f, top = 0f, right = size.width, bottom = clipBottom) {
        var x = -clipBottom
        while (x < size.width + clipBottom) {
            drawLine(
                color = stripeColor,
                start = Offset(x, clipBottom),
                end = Offset(x + clipBottom, 0f),
                strokeWidth = widthPx
            )
            x += step
        }
    }
}

/** 绘制精密 CRT 点阵底纹。 */
internal fun Modifier.zzzDotMatrix(
    dotColor: Color = Color.White.copy(alpha = 0.045f),
    step: Dp = 12.dp,
    radius: Dp = 0.8.dp
): Modifier = drawBehind {
    val stepPx = step.toPx().coerceAtLeast(4f)
    val radiusPx = radius.toPx()
    var y = stepPx * 0.5f
    while (y < size.height) {
        var x = stepPx * 0.5f
        while (x < size.width) {
            drawCircle(color = dotColor, radius = radiusPx, center = Offset(x, y))
            x += stepPx
        }
        y += stepPx
    }
}

/** 外黑粗框 + 内金属灰细框的双层硬件机壳描边（不占用布局 padding）。 */
internal fun Modifier.zzzHardwareBorder(
    shape: Shape,
    outerColor: Color = ZzzBorderHard,
    innerColor: Color = ZzzBorderMetal,
    outerWidth: Dp = 2.dp,
    innerWidth: Dp = 1.dp
): Modifier = drawWithCache {
    val outerPx = outerWidth.toPx()
    val innerPx = innerWidth.toPx()
    val outerInset = outerPx / 2f
    val innerInset = outerPx + innerPx / 2f

    val outerSize = Size(
        (size.width - outerPx).coerceAtLeast(0f),
        (size.height - outerPx).coerceAtLeast(0f)
    )
    val innerSize = Size(
        (size.width - outerPx * 2f - innerPx).coerceAtLeast(0f),
        (size.height - outerPx * 2f - innerPx).coerceAtLeast(0f)
    )
    val outerOutline = shape.createOutline(outerSize, layoutDirection, this)
    val innerOutline = shape.createOutline(innerSize, layoutDirection, this)

    onDrawWithContent {
        drawContent()
        if (innerSize.width > 0f && innerSize.height > 0f && innerPx > 0f) {
            translate(innerInset, innerInset) {
                drawOutline(innerOutline, innerColor, style = Stroke(width = innerPx))
            }
        }
        if (outerSize.width > 0f && outerSize.height > 0f && outerPx > 0f) {
            translate(outerInset, outerInset) {
                drawOutline(outerOutline, outerColor, style = Stroke(width = outerPx))
            }
        }
    }
}

/** 简洁硬阴影，用于必要浮层与街机按键。 */
internal fun Modifier.zzzHardShadow(shape: Shape, offset: Dp = 3.dp): Modifier = drawWithCache {
    val shadowOutline = shape.createOutline(size, layoutDirection, this)
    val shift = offset.toPx()
    onDrawWithContent {
        translate(shift, shift) { drawOutline(shadowOutline, ZzzBorderHard) }
        drawContent()
    }
}
