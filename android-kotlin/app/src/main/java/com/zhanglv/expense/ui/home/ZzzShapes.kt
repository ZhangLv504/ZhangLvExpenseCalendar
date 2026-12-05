package com.zhanglv.expense.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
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

// 绝区零（新艾利都 / 绳网 / HDD 终端）核心色板
internal val ZzzBgDeep = Color(0xFF0B0B0E)
internal val ZzzBgStripe = Color(0xFF14141A)
internal val ZzzCrtScreen = Color(0xFF090A0D)
internal val ZzzSurface = Color(0xFF1A1B20)
internal val ZzzSurfaceHigh = Color(0xFF25262E)
internal val ZzzRecessed = Color(0xFF111216)

internal val ZzzAcidGreen = Color(0xFFD8FA00)
internal val ZzzAcidGreenStripe = Color(0xFFB5D600)
internal val ZzzSignalOrange = Color(0xFFFF6600)
internal val ZzzCyan = Color(0xFF00E5FF)
internal val ZzzAlertRed = Color(0xFFFF3B30)

internal val ZzzBorderHard = Color(0xFF000000)
internal val ZzzBorderMetal = Color(0xFF434550)
internal val ZzzBorderBright = Color(0xFF6B6E7D)
internal val ZzzBorderMuted = Color(0xFF2B2C35)

internal val ZzzInkWhite = Color(0xFFF6F7F9)
internal val ZzzInkMuted = Color(0xFF9699A6)

internal val ZzzChartPalette = listOf(
    ZzzAcidGreen,
    ZzzSignalOrange,
    ZzzCyan,
    ZzzAlertRed,
    Color(0xFFB366FF),
    Color(0xFFFFE600),
    Color(0xFFFF6B9D),
    ZzzInkMuted
)

// 硬件机壳与胶囊几何形状（三圆一硬角 + 重型胶囊）
internal val ZzzPanelShape = RoundedCornerShape(
    topStart = 20.dp,
    topEnd = 20.dp,
    bottomEnd = 20.dp,
    bottomStart = 4.dp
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

/** 无缝循环流动斜纹相位 (0f..1f)。 */
@Composable
internal fun rememberZzzStripePhase(durationMillis: Int = 2600): Float {
    val transition = rememberInfiniteTransition(label = "zzz_stripe_phase")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "zzz_stripe_offset"
    )
    return phase
}

/** 录像带 / 终端指示灯呼吸透明度。 */
@Composable
internal fun rememberZzzPulseAlpha(minAlpha: Float = 0.35f, durationMillis: Int = 1400): Float {
    val transition = rememberInfiniteTransition(label = "zzz_pulse_alpha")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = minAlpha,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zzz_pulse"
    )
    return alpha
}

/** ZZZ 主菜单/绳网经典宽幅深炭灰 45° 斜纹背景 + 极克制横向扫描线。 */
internal fun Modifier.zzzWallpaper(): Modifier = drawBehind {
    drawRect(ZzzBgDeep)
    val stripeWidth = 18.dp.toPx()
    val spacing = 36.dp.toPx()
    clipRect {
        var x = -size.height - spacing
        while (x < size.width + size.height + spacing) {
            drawLine(
                color = ZzzBgStripe,
                start = Offset(x, size.height),
                end = Offset(x + size.height, 0f),
                strokeWidth = stripeWidth
            )
            x += spacing
        }
        val scanStep = 4.dp.toPx()
        val scanWidth = 1.dp.toPx()
        val scanColor = Color.Black.copy(alpha = 0.08f)
        var y = 0f
        while (y < size.height) {
            drawLine(scanColor, Offset(0f, y), Offset(size.width, y), strokeWidth = scanWidth)
            y += scanStep
        }
    }
}

/** 在边界内绘制 45° 斜向竞速条纹，支持无缝循环相位偏移。 */
internal fun Modifier.zzzDiagonalStripes(
    stripeColor: Color,
    spacing: Dp = 10.dp,
    strokeWidth: Dp = 3.dp,
    maxHeight: Dp? = null,
    phase: Float = 0f
): Modifier = drawBehind {
    val step = spacing.toPx().coerceAtLeast(2f)
    val widthPx = strokeWidth.toPx()
    val clipBottom = maxHeight?.toPx()?.coerceAtMost(size.height) ?: size.height
    val offsetPx = (phase % 1f) * step
    clipRect(left = 0f, top = 0f, right = size.width, bottom = clipBottom) {
        var x = -clipBottom - step + offsetPx
        while (x < size.width + clipBottom + step) {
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

/** 绘制真实《绝区零》黑橙/黑红 45° 警戒斜纹条带。 */
internal fun Modifier.zzzHazardBar(
    primary: Color = ZzzSignalOrange,
    secondary: Color = ZzzBorderHard,
    stripeWidth: Dp = 8.dp,
    phase: Float = 0f
): Modifier = drawBehind {
    drawRect(secondary)
    val widthPx = stripeWidth.toPx().coerceAtLeast(2f)
    val step = widthPx * 2.828f
    val offsetPx = (phase % 1f) * step
    clipRect {
        var x = -size.height - step + offsetPx
        while (x < size.width + size.height + step) {
            drawLine(
                color = primary,
                start = Offset(x, size.height),
                end = Offset(x + size.height, 0f),
                strokeWidth = widthPx
            )
            x += step
        }
    }
}

/** 绘制 CRT 显像管横向扫描线。 */
internal fun Modifier.zzzCrtScanlines(
    lineColor: Color = Color.Black.copy(alpha = 0.28f),
    step: Dp = 3.dp
): Modifier = drawBehind {
    val stepPx = step.toPx().coerceAtLeast(2f)
    val linePx = 1.dp.toPx()
    var y = stepPx * 0.5f
    while (y < size.height) {
        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = linePx)
        y += stepPx
    }
}

/** 在 CRT 监视器屏幕四角绘制取景框折角 ┌ ┐ └ ┘。 */
internal fun Modifier.zzzViewfinderCorners(
    color: Color = ZzzBorderBright,
    length: Dp = 8.dp,
    strokeWidth: Dp = 1.5.dp,
    inset: Dp = 6.dp
): Modifier = drawWithContent {
    drawContent()
    val len = length.toPx()
    val sw = strokeWidth.toPx()
    val pad = inset.toPx()
    val r = size.width - pad
    val b = size.height - pad
    if (r > pad + len && b > pad + len) {
        // 左上
        drawLine(color, Offset(pad, pad), Offset(pad + len, pad), sw)
        drawLine(color, Offset(pad, pad), Offset(pad, pad + len), sw)
        // 右上
        drawLine(color, Offset(r - len, pad), Offset(r, pad), sw)
        drawLine(color, Offset(r, pad), Offset(r, pad + len), sw)
        // 左下
        drawLine(color, Offset(pad, b - len), Offset(pad, b), sw)
        drawLine(color, Offset(pad, b), Offset(pad + len, b), sw)
        // 右下
        drawLine(color, Offset(r - len, b), Offset(r, b), sw)
        drawLine(color, Offset(r, b - len), Offset(r, b), sw)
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
