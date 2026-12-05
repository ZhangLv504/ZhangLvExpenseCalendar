package com.zhanglv.expense.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** 仅在右上角切一个斜角的形状；斜切的是底板，文字与热区保持水平矩形。 */
fun topEndCutShape(cut: Dp): Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val c = with(density) { cut.toPx() }
            .coerceAtMost(minOf(size.width, size.height) / 2f)
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width - c, 0f)
            lineTo(size.width, c)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

fun buttonShapeFor(metrics: ThemeMetrics): Shape = when (metrics.buttonShape) {
    ButtonShape.CUT_CORNER -> topEndCutShape(metrics.buttonCut)
    ButtonShape.CAPSULE -> RoundedCornerShape(percent = 50)
    ButtonShape.ROUNDED -> RoundedCornerShape(metrics.buttonCut)
}

fun cardShapeFor(metrics: ThemeMetrics): Shape =
    if (metrics.cardCut > 0.dp) topEndCutShape(metrics.cardCut) else RoundedCornerShape(metrics.cardRadius)
