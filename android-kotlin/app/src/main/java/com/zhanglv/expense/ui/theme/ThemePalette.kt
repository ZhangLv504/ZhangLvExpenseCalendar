package com.zhanglv.expense.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs

/**
 * 一套风格的颜色角色。
 *
 * 六个基础角色与按下色全部取自对应风格 skill 的色板（SKILL.md + references/components.md），
 * 其余 Material3 角色按下面的派生规则计算，不引入风格之外的臆造品牌色。
 */
data class ThemePalette(
    val background: Color,
    val surface: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val outline: Color,
    val error: Color,
    val primaryPressed: Color,
    val accent: Color
) {

    /** 风格自带完整底色与文字色，明暗由风格决定，不跟随系统。 */
    val isDark: Boolean get() = background.luminance() < 0.5f

    /** 分组头与次级面板：背景与表面之间。 */
    val surfaceVariant: Color get() = lerp(background, surface, 0.55f)

    /** 列表分隔线：边界色半透明。 */
    val outlineVariant: Color get() = outline.copy(alpha = 0.45f)

    /** 选中态底色：主操作色低比例叠在表面上（不透明）。 */
    val primaryContainer: Color get() = lerp(surface, primary, 0.18f)

    /** 次级强调：次文字与主操作色混合。 */
    val secondary: Color get() = lerp(onSurfaceVariant, primary, 0.45f)

    /**
     * 图表序列：主色 → 主色 ±40° 色相 → 错误 → 辅助强调 → 边界 → 次文字 → 主色降饱和。
     * 实现时需按各风格实际底色复核非文本图形 3:1 对比度。
     */
    val chartColors: List<Color> by lazy {
        val hsl = ThemeColorMath.toHsl(primary)
        fun shifted(degree: Float, saturationScale: Float = 1f): Color = ThemeColorMath.fromHsl(
            hue = hsl[0] + degree,
            saturation = hsl[1] * saturationScale,
            lightness = hsl[2]
        )
        listOf(
            primary,
            shifted(40f),
            shifted(-40f),
            error,
            accent,
            outline,
            onSurfaceVariant,
            shifted(0f, 0.45f)
        )
    }

    fun toColorScheme(): ColorScheme {
        val base = if (isDark) darkColorScheme() else lightColorScheme()
        return base.copy(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onSurface,
            inversePrimary = primary,
            secondary = secondary,
            onSecondary = background,
            secondaryContainer = surfaceVariant,
            onSecondaryContainer = onSurface,
            tertiary = accent,
            onTertiary = background,
            tertiaryContainer = surfaceVariant,
            onTertiaryContainer = onSurface,
            background = background,
            onBackground = onSurface,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceTint = primary,
            surfaceBright = lerp(surface, onSurface, 0.06f),
            surfaceDim = lerp(background, surface, 0.5f),
            surfaceContainerLowest = background,
            surfaceContainerLow = lerp(background, surface, 0.5f),
            surfaceContainer = surface,
            surfaceContainerHigh = lerp(surface, onSurface, 0.05f),
            surfaceContainerHighest = lerp(surface, onSurface, 0.10f),
            inverseSurface = onSurface,
            inverseOnSurface = background,
            error = error,
            onError = background,
            errorContainer = lerp(surface, error, 0.22f),
            onErrorContainer = error,
            outline = outline,
            outlineVariant = outlineVariant,
            scrim = Color.Black.copy(alpha = 0.6f)
        )
    }
}

/** skill 未给出辅助强调色时，按主色色相 +40°、饱和度 0.7 派生。 */
internal fun derivedAccent(primary: Color): Color {
    val hsl = ThemeColorMath.toHsl(primary)
    return ThemeColorMath.fromHsl(
        hue = hsl[0] + 40f,
        saturation = hsl[1] * 0.7f,
        lightness = hsl[2]
    )
}

/** 颜色换算：只用于派生图表序列与辅助强调色，不参与任何金额运算。 */
internal object ThemeColorMath {

    /** RGB(0..1) → HSL（色相 0..360，饱和度与亮度 0..1）。 */
    fun toHsl(color: Color): FloatArray {
        val r = color.red
        val g = color.green
        val b = color.blue
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val lightness = (max + min) / 2f
        val delta = max - min
        if (delta == 0f) return floatArrayOf(0f, 0f, lightness)
        val saturation = delta / (1f - abs(2f * lightness - 1f))
        val rawHue = when (max) {
            r -> ((g - b) / delta) % 6f
            g -> ((b - r) / delta) + 2f
            else -> ((r - g) / delta) + 4f
        } * 60f
        val hue = if (rawHue < 0f) rawHue + 360f else rawHue
        return floatArrayOf(hue, saturation, lightness)
    }

    /** HSL → 不透明颜色。 */
    fun fromHsl(hue: Float, saturation: Float, lightness: Float): Color {
        val h = ((hue % 360f) + 360f) % 360f
        val s = saturation.coerceIn(0f, 1f)
        val l = lightness.coerceIn(0f, 1f)
        val c = (1f - abs(2f * l - 1f)) * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = l - c / 2f
        val rgb = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Color(rgb.first + m, rgb.second + m, rgb.third + m, 1f)
    }
}
