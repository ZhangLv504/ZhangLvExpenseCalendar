package com.zhanglv.expense.ui.home

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

internal val ZzzAcidGreen = Color(0xFFD8FA00)

internal val ZzzAssetCardShape = GenericShape { size, _ ->
    val width = size.width
    val height = size.height
    val rise = min(width * 0.075f, height * 0.12f)
    moveTo(width * 0.025f, rise)
    lineTo(width * 0.14f, rise * 0.89f)
    lineTo(width * 0.158f, rise * 0.96f)
    lineTo(width * 0.43f, rise * 0.62f)
    lineTo(width * 0.46f, rise * 0.73f)
    lineTo(width * 0.96f, 0f)
    lineTo(width, rise * 0.16f)
    lineTo(width * 0.968f, height * 0.75f)
    lineTo(width * 0.989f, height * 0.91f)
    lineTo(width * 0.72f, height * 0.975f)
    lineTo(width * 0.708f, height * 0.95f)
    lineTo(width * 0.33f, height)
    lineTo(width * 0.32f, height * 0.982f)
    lineTo(width * 0.02f, height)
    lineTo(0f, height * 0.83f)
    close()
}

internal val ZzzAddButtonShape = GenericShape { size, _ ->
    val width = size.width
    val height = size.height
    val cut = min(width * 0.10f, height * 0.55f)
    moveTo(cut, height * 0.14f)
    lineTo(width - cut * 0.60f, 0f)
    lineTo(width, height * 0.25f)
    lineTo(width - cut * 0.88f, height * 0.91f)
    lineTo(cut * 0.61f, height)
    lineTo(0f, height * 0.76f)
    close()
}

internal val ZzzStickerShape = GenericShape { size, _ ->
    val width = size.width
    val height = size.height
    moveTo(width * 0.06f, height * 0.12f)
    lineTo(width * 0.91f, 0f)
    lineTo(width * 0.94f, height * 0.21f)
    lineTo(width * 0.93f, height * 0.31f)
    lineTo(width, height * 0.81f)
    lineTo(width * 0.04f, height)
    lineTo(width * 0.018f, height * 0.70f)
    lineTo(width * 0.03f, height * 0.57f)
    close()
}

internal val ZzzTabStickerShape = GenericShape { size, _ ->
    val width = size.width
    val height = size.height
    moveTo(width * 0.12f, height * 0.09f)
    lineTo(width * 0.83f, 0f)
    lineTo(width, height * 0.20f)
    lineTo(width * 0.87f, height * 0.90f)
    lineTo(width * 0.16f, height)
    lineTo(0f, height * 0.76f)
    close()
}

internal val ZzzInfoPanelShape = GenericShape { size, _ ->
    val width = size.width
    val height = size.height
    val cut = min(width * 0.055f, height * 0.12f)
    moveTo(0f, cut)
    lineTo(width * 0.69f, 0f)
    lineTo(width - cut, 0f)
    lineTo(width, cut)
    lineTo(width, height - cut)
    lineTo(width * 0.30f, height)
    lineTo(cut, height)
    lineTo(0f, height - cut)
    close()
}

internal val ZzzBrushShape = GenericShape { size, _ ->
    val width = size.width
    val height = size.height
    moveTo(width * 0.018f, height * 0.26f)
    lineTo(width * 0.25f, height * 0.20f)
    lineTo(width * 0.265f, height * 0.26f)
    lineTo(width * 0.59f, height * 0.11f)
    lineTo(width * 0.83f, height * 0.07f)
    lineTo(width * 0.99f, 0f)
    lineTo(width * 0.978f, height * 0.21f)
    lineTo(width, height * 0.69f)
    lineTo(width * 0.71f, height * 0.84f)
    lineTo(width * 0.40f, height * 0.86f)
    lineTo(width * 0.39f, height * 0.80f)
    lineTo(width * 0.012f, height)
    lineTo(0f, height * 0.67f)
    close()
}

/** Draws the same outline offset diagonally, with a flat black fill. */
internal fun Modifier.zzzHardShadow(shape: Shape, offset: Dp = 4.dp): Modifier = drawWithCache {
    val shadowOutline = shape.createOutline(size, layoutDirection, this)
    val shift = offset.toPx()
    onDrawWithContent {
        translate(shift, shift) { drawOutline(shadowOutline, Color.Black) }
        drawContent()
    }
}
