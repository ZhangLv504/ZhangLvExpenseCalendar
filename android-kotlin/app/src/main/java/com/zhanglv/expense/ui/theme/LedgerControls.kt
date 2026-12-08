package com.zhanglv.expense.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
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
import com.zhanglv.expense.ui.home.ZzzCyan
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

internal enum class ZzzBangbooMood {
    HAPPY,
    ALERT,
    WORRIED
}

/** 邦布电子眼自然眨眼缩放 (0.14f..1f)。 */
@Composable
private fun rememberZzzBangbooBlink(): Float {
    val transition = rememberInfiniteTransition(label = "zzz_bangboo_blink")
    val blink by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3600
                1f at 0
                1f at 3150
                0.14f at 3270
                1f at 3410
                1f at 3600
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "blink_scale"
    )
    return blink
}

/**
 * 原创《绝区零》01 号邦布「伊埃斯 (Eous)」多层次矢量形象：
 * 经典白色机械兔耳 + 圆润机身 + 01 号活力橙围脖 + 纯黑 CRT 电子脸屏与动态电子眼。
 */
@Composable
internal fun ZzzBangbooMascot(
    modifier: Modifier = Modifier,
    mood: ZzzBangbooMood = ZzzBangbooMood.HAPPY,
    showBody: Boolean = true,
    eyeColorOverride: Color? = null
) {
    val blink = rememberZzzBangbooBlink()
    val eyeColor = eyeColorOverride ?: when (mood) {
        ZzzBangbooMood.HAPPY -> ZzzAcidGreen
        ZzzBangbooMood.ALERT -> ZzzCyan
        ZzzBangbooMood.WORRIED -> ZzzSignalOrange
    }

    Canvas(modifier) {
        val s = minOf(size.width, size.height)
        val ox = (size.width - s) / 2f
        val oy = (size.height - s) / 2f
        val outline = (s * 0.036f).coerceAtLeast(1.2.dp.toPx())
        val whiteShell = Color(0xFFF3F4F8)
        val shadowShell = Color(0xFFD0D4DF)

        if (showBody) {
            // 1. 双兔耳（带外黑描边、金属内凹槽与耳尖灯）
            drawBangbooEar(
                pivot = Offset(ox + s * 0.37f, oy + s * 0.27f),
                earW = s * 0.13f,
                earH = s * 0.24f,
                angle = -14f,
                shellColor = whiteShell,
                tipColor = ZzzAcidGreen,
                outline = outline
            )
            drawBangbooEar(
                pivot = Offset(ox + s * 0.63f, oy + s * 0.27f),
                earW = s * 0.13f,
                earH = s * 0.24f,
                angle = 14f,
                shellColor = whiteShell,
                tipColor = ZzzSignalOrange,
                outline = outline
            )

            // 2. 双小短脚
            val footW = s * 0.14f
            val footH = s * 0.08f
            val footY = oy + s * 0.88f
            val footR = CornerRadius(footH * 0.45f, footH * 0.45f)
            drawRoundRect(ZzzSurfaceHigh, Offset(ox + s * 0.31f, footY), Size(footW, footH), footR)
            drawRoundRect(ZzzBorderHard, Offset(ox + s * 0.31f, footY), Size(footW, footH), footR, Stroke(outline))
            drawRoundRect(ZzzSurfaceHigh, Offset(ox + s * 0.55f, footY), Size(footW, footH), footR)
            drawRoundRect(ZzzBorderHard, Offset(ox + s * 0.55f, footY), Size(footW, footH), footR, Stroke(outline))

            // 3. 呆萌双短臂
            rotate(-22f, pivot = Offset(ox + s * 0.26f, oy + s * 0.63f)) {
                val armR = CornerRadius(s * 0.055f, s * 0.055f)
                drawRoundRect(shadowShell, Offset(ox + s * 0.17f, oy + s * 0.61f), Size(s * 0.12f, s * 0.20f), armR)
                drawRoundRect(ZzzBorderHard, Offset(ox + s * 0.17f, oy + s * 0.61f), Size(s * 0.12f, s * 0.20f), armR, Stroke(outline))
            }
            rotate(22f, pivot = Offset(ox + s * 0.74f, oy + s * 0.63f)) {
                val armR = CornerRadius(s * 0.055f, s * 0.055f)
                drawRoundRect(shadowShell, Offset(ox + s * 0.71f, oy + s * 0.61f), Size(s * 0.12f, s * 0.20f), armR)
                drawRoundRect(ZzzBorderHard, Offset(ox + s * 0.71f, oy + s * 0.61f), Size(s * 0.12f, s * 0.20f), armR, Stroke(outline))
            }

            // 4. 圆润机身
            val bodyL = ox + s * 0.27f
            val bodyT = oy + s * 0.56f
            val bodyW = s * 0.46f
            val bodyH = s * 0.35f
            val bodyR = CornerRadius(s * 0.16f, s * 0.16f)
            drawRoundRect(whiteShell, Offset(bodyL, bodyT), Size(bodyW, bodyH), bodyR)
            drawRoundRect(ZzzBorderHard, Offset(bodyL, bodyT), Size(bodyW, bodyH), bodyR, Stroke(outline))

            // 5. 大圆滚头部
            val headL = ox + s * 0.21f
            val headT = oy + s * 0.22f
            val headW = s * 0.58f
            val headH = s * 0.39f
            val headR = CornerRadius(s * 0.18f, s * 0.18f)
            drawRoundRect(whiteShell, Offset(headL, headT), Size(headW, headH), headR)
            drawRoundRect(ZzzBorderHard, Offset(headL, headT), Size(headW, headH), headR, Stroke(outline))

            // 6. 01 号活力橙围脖 + 飘带 + 01 铭牌
            rotate(12f, pivot = Offset(ox + s * 0.62f, oy + s * 0.62f)) {
                val tailR = CornerRadius(s * 0.04f, s * 0.04f)
                drawRoundRect(ZzzSignalOrange, Offset(ox + s * 0.57f, oy + s * 0.58f), Size(s * 0.13f, s * 0.18f), tailR)
                drawRoundRect(ZzzBorderHard, Offset(ox + s * 0.57f, oy + s * 0.58f), Size(s * 0.13f, s * 0.18f), tailR, Stroke(outline))
            }
            val scarfL = ox + s * 0.24f
            val scarfT = oy + s * 0.54f
            val scarfW = s * 0.52f
            val scarfH = s * 0.11f
            val scarfR = CornerRadius(scarfH * 0.5f, scarfH * 0.5f)
            drawRoundRect(ZzzSignalOrange, Offset(scarfL, scarfT), Size(scarfW, scarfH), scarfR)
            drawRoundRect(ZzzBorderHard, Offset(scarfL, scarfT), Size(scarfW, scarfH), scarfR, Stroke(outline))

            // 围脖中央 "01" 黑色小铭牌
            val tagW = s * 0.16f
            val tagH = s * 0.085f
            val tagL = ox + (s - tagW) / 2f
            val tagT = scarfT + (scarfH - tagH) / 2f
            drawRoundRect(ZzzCrtScreen, Offset(tagL, tagT), Size(tagW, tagH), CornerRadius(tagH * 0.3f, tagH * 0.3f))
            val digitStroke = (s * 0.015f).coerceAtLeast(1.dp.toPx())
            // "0"
            drawRoundRect(
                color = ZzzInkWhite,
                topLeft = Offset(tagL + tagW * 0.20f, tagT + tagH * 0.24f),
                size = Size(tagW * 0.24f, tagH * 0.52f),
                cornerRadius = CornerRadius(tagW * 0.10f, tagW * 0.10f),
                style = Stroke(digitStroke)
            )
            // "1"
            drawLine(
                color = ZzzAcidGreen,
                start = Offset(tagL + tagW * 0.68f, tagT + tagH * 0.24f),
                end = Offset(tagL + tagW * 0.68f, tagT + tagH * 0.76f),
                strokeWidth = digitStroke,
                cap = StrokeCap.Round
            )

            // 7. 弧面纯黑 CRT 电子脸屏 + 动态电子眼
            drawBangbooFaceScreen(
                left = ox + s * 0.275f,
                top = oy + s * 0.27f,
                width = s * 0.45f,
                height = s * 0.26f,
                mood = mood,
                eyeColor = eyeColor,
                blink = blink,
                outline = outline
            )
        } else {
            // 紧凑头像徽标模式（顶栏 & 快捷菜单）
            drawBangbooEar(
                pivot = Offset(ox + s * 0.34f, oy + s * 0.27f),
                earW = s * 0.16f,
                earH = s * 0.27f,
                angle = -14f,
                shellColor = whiteShell,
                tipColor = ZzzAcidGreen,
                outline = outline
            )
            drawBangbooEar(
                pivot = Offset(ox + s * 0.66f, oy + s * 0.27f),
                earW = s * 0.16f,
                earH = s * 0.27f,
                angle = 14f,
                shellColor = whiteShell,
                tipColor = ZzzSignalOrange,
                outline = outline
            )
            val headL = ox + s * 0.10f
            val headT = oy + s * 0.23f
            val headW = s * 0.80f
            val headH = s * 0.60f
            val headR = CornerRadius(s * 0.24f, s * 0.24f)
            drawRoundRect(whiteShell, Offset(headL, headT), Size(headW, headH), headR)
            drawRoundRect(ZzzBorderHard, Offset(headL, headT), Size(headW, headH), headR, Stroke(outline))

            // 颈部橙色围脖小点缀
            val scarfL = ox + s * 0.22f
            val scarfT = oy + s * 0.80f
            val scarfW = s * 0.56f
            val scarfH = s * 0.14f
            val scarfR = CornerRadius(scarfH * 0.5f, scarfH * 0.5f)
            drawRoundRect(ZzzSignalOrange, Offset(scarfL, scarfT), Size(scarfW, scarfH), scarfR)
            drawRoundRect(ZzzBorderHard, Offset(scarfL, scarfT), Size(scarfW, scarfH), scarfR, Stroke(outline))

            drawBangbooFaceScreen(
                left = ox + s * 0.18f,
                top = oy + s * 0.31f,
                width = s * 0.64f,
                height = s * 0.42f,
                mood = mood,
                eyeColor = eyeColor,
                blink = blink,
                outline = outline
            )
        }
    }
}

private fun DrawScope.drawBangbooEar(
    pivot: Offset,
    earW: Float,
    earH: Float,
    angle: Float,
    shellColor: Color,
    tipColor: Color,
    outline: Float
) {
    rotate(angle, pivot = pivot) {
        val left = pivot.x - earW / 2f
        val top = pivot.y - earH
        val r = CornerRadius(earW * 0.48f, earW * 0.48f)
        drawRoundRect(shellColor, Offset(left, top), Size(earW, earH + outline), r)
        drawRoundRect(ZzzBorderHard, Offset(left, top), Size(earW, earH + outline), r, Stroke(outline))
        // 内凹暗槽与发光耳尖灯
        val slotW = earW * 0.34f
        val slotH = earH * 0.46f
        drawRoundRect(
            color = ZzzCrtScreen,
            topLeft = Offset(pivot.x - slotW / 2f, top + earH * 0.26f),
            size = Size(slotW, slotH),
            cornerRadius = CornerRadius(slotW * 0.5f, slotW * 0.5f)
        )
        drawCircle(
            color = tipColor,
            radius = (earW * 0.18f).coerceAtLeast(1.2.dp.toPx()),
            center = Offset(pivot.x, top + earH * 0.14f)
        )
    }
}

private fun DrawScope.drawBangbooFaceScreen(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    mood: ZzzBangbooMood,
    eyeColor: Color,
    blink: Float,
    outline: Float
) {
    val screenR = CornerRadius(height * 0.38f, height * 0.38f)
    drawRoundRect(ZzzCrtScreen, Offset(left, top), Size(width, height), screenR)
    drawRoundRect(ZzzBorderMetal, Offset(left, top), Size(width, height), screenR, Stroke(outline * 0.75f))

    // 左上角玻璃微反光
    drawCircle(
        color = Color.White.copy(alpha = 0.35f),
        radius = (width * 0.045f).coerceAtLeast(1.dp.toPx()),
        center = Offset(left + width * 0.13f, top + height * 0.22f)
    )

    val eyeStroke = (width * 0.085f).coerceAtLeast(1.4.dp.toPx())
    val cy = top + height * 0.50f
    val halfEyeH = height * 0.14f * blink

    when (mood) {
        ZzzBangbooMood.HAPPY -> {
            val leftEye = Path().apply {
                moveTo(left + width * 0.20f, cy + halfEyeH)
                lineTo(left + width * 0.31f, cy - halfEyeH)
                lineTo(left + width * 0.42f, cy + halfEyeH)
            }
            val rightEye = Path().apply {
                moveTo(left + width * 0.58f, cy + halfEyeH)
                lineTo(left + width * 0.69f, cy - halfEyeH)
                lineTo(left + width * 0.80f, cy + halfEyeH)
            }
            drawPath(leftEye, eyeColor, style = Stroke(eyeStroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(rightEye, eyeColor, style = Stroke(eyeStroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // 微笑弧线
            val smile = Path().apply {
                moveTo(left + width * 0.43f, top + height * 0.74f)
                quadraticTo(left + width * 0.50f, top + height * 0.84f, left + width * 0.57f, top + height * 0.74f)
            }
            drawPath(smile, eyeColor, style = Stroke(eyeStroke * 0.7f, cap = StrokeCap.Round))
        }
        ZzzBangbooMood.ALERT -> {
            val eyeW = width * 0.14f
            val eyeH = (height * 0.34f * blink).coerceAtLeast(eyeStroke)
            val eyeR = CornerRadius(eyeW * 0.5f, eyeW * 0.5f)
            drawRoundRect(
                color = eyeColor,
                topLeft = Offset(left + width * 0.24f, cy - eyeH / 2f),
                size = Size(eyeW, eyeH),
                cornerRadius = eyeR
            )
            drawRoundRect(
                color = eyeColor,
                topLeft = Offset(left + width * 0.62f, cy - eyeH / 2f),
                size = Size(eyeW, eyeH),
                cornerRadius = eyeR
            )
            if (blink > 0.5f) {
                val dotR = (width * 0.03f).coerceAtLeast(0.8.dp.toPx())
                drawCircle(Color.White, dotR, Offset(left + width * 0.29f, cy - eyeH * 0.22f))
                drawCircle(Color.White, dotR, Offset(left + width * 0.67f, cy - eyeH * 0.22f))
            }
        }
        ZzzBangbooMood.WORRIED -> {
            val leftEye = Path().apply {
                moveTo(left + width * 0.22f, cy - halfEyeH)
                lineTo(left + width * 0.38f, cy)
                lineTo(left + width * 0.22f, cy + halfEyeH)
            }
            val rightEye = Path().apply {
                moveTo(left + width * 0.78f, cy - halfEyeH)
                lineTo(left + width * 0.62f, cy)
                lineTo(left + width * 0.78f, cy + halfEyeH)
            }
            drawPath(leftEye, eyeColor, style = Stroke(eyeStroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(rightEye, eyeColor, style = Stroke(eyeStroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // 波浪小嘴
            val wave = Path().apply {
                moveTo(left + width * 0.40f, top + height * 0.78f)
                lineTo(left + width * 0.46f, top + height * 0.72f)
                lineTo(left + width * 0.54f, top + height * 0.78f)
                lineTo(left + width * 0.60f, top + height * 0.72f)
            }
            drawPath(wave, eyeColor, style = Stroke(eyeStroke * 0.68f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** 绝区零「邦布电子眼」头像徽标（委派给 ZzzBangbooMascot）。 */
@Composable
internal fun ZzzBangbooIcon(
    modifier: Modifier = Modifier,
    eyeColor: Color = ZzzAcidGreen,
    mood: ZzzBangbooMood = ZzzBangbooMood.HAPPY
) {
    ZzzBangbooMascot(
        modifier = modifier,
        mood = mood,
        showBody = false,
        eyeColorOverride = if (eyeColor == ZzzAcidGreen) null else eyeColor
    )
}

/** 邦布互动对话气泡胶囊。 */
@Composable
internal fun ZzzBangbooSpeechPill(
    text: String,
    mood: ZzzBangbooMood = ZzzBangbooMood.HAPPY,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val border = when (mood) {
        ZzzBangbooMood.HAPPY -> ZzzBorderMetal
        ZzzBangbooMood.ALERT -> ZzzCyan.copy(alpha = 0.65f)
        ZzzBangbooMood.WORRIED -> ZzzSignalOrange.copy(alpha = 0.8f)
    }
    Row(
        modifier = modifier
            .clip(ZzzPillShape)
            .background(ZzzCrtScreen)
            .border(1.2.dp, border, ZzzPillShape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ZzzBangbooMascot(
            modifier = Modifier.size(28.dp),
            mood = mood,
            showBody = true
        )
        Text(
            text = "嗯呢·",
            style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
            color = if (mood == ZzzBangbooMood.WORRIED) ZzzSignalOrange else ZzzAcidGreen
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = ZzzInkWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (onClick != null) {
            Text(
                text = "▸",
                style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                color = ZzzInkMuted
            )
        }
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

/** 绝区零 CRT 空信号终端态（配备完整 01 号邦布，非 ZZZ 主题保持简洁居中文字）。 */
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
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ZzzBangbooMascot(
            modifier = Modifier.size(72.dp),
            mood = ZzzBangbooMood.ALERT,
            showBody = true
        )
        Box(
            modifier = Modifier
                .clip(ZzzPillShape)
                .background(ZzzSurfaceHigh)
                .border(1.dp, ZzzBorderMetal, ZzzPillShape)
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(
                text = "BANG-BOO 01 // NO SIGNAL",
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
    modifier: Modifier = Modifier,
    previousDescription: String = "上个月",
    nextDescription: String = "下个月"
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
                contentDescription = previousDescription,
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
                contentDescription = nextDescription,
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

/** 绝区零能量槽：三色渐变横向流动 + 进度生长动画（超支时改用橙绿警示渐变）。 */
@Composable
internal fun ZzzProgressBar(
    progress: Float,
    over: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "zzz_progress_grow"
    )
    val phase = rememberZzzStripePhase(1800)
    val gradient = if (over) {
        listOf(ZzzSignalOrange, ZzzAcidGreen, ZzzCyan, ZzzSignalOrange)
    } else {
        listOf(ZzzAcidGreen, ZzzCyan, ZzzSignalOrange, ZzzAcidGreen)
    }
    Box(
        modifier = modifier
            .height(height)
            .clip(ZzzPillShape)
            .background(ZzzCrtScreen)
            .border(1.5.dp, if (over) ZzzSignalOrange else ZzzBorderMetal, ZzzPillShape)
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
            if (animated > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animated)
                        .fillMaxHeight()
                        .clip(ZzzPillShape)
                        .drawBehind {
                            // 渐变相位横向滚动：一个周期正好扫过两倍宽度，首尾同色无缝循环
                            val shift = phase * size.width * 2f
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = gradient,
                                    start = Offset(shift - size.width, 0f),
                                    end = Offset(shift, 0f)
                                )
                            )
                            // 叠加流动高光斜纹，强化绝区零终端质感
                            val step = 12.dp.toPx()
                            val offset = phase * step
                            var x = -size.height - step + offset
                            while (x < size.width + size.height + step) {
                                drawLine(
                                    color = Color.White.copy(alpha = 0.22f),
                                    start = Offset(x, size.height),
                                    end = Offset(x + size.height, 0f),
                                    strokeWidth = 2.dp.toPx()
                                )
                                x += step
                            }
                        }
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
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None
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
        visualTransformation = visualTransformation,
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
