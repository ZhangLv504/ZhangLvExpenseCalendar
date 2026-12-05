package com.zhanglv.expense.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

val LocalAppThemeStyle = staticCompositionLocalOf { AppThemeStyle.DEFAULT }

@Composable
fun ZhangLvTheme(
    style: AppThemeStyle = AppThemeStyle.DEFAULT,
    content: @Composable () -> Unit
) {
    val colors = remember(style) {
        val base = if (style.dark) darkColorScheme() else lightColorScheme()
        val variant = lerp(style.surface, style.text, 0.08f)
        val selected = lerp(style.surface, style.selection, 0.17f)
        val error = when {
            style == AppThemeStyle.ZENLESS -> Color(0xFFFF453A)
            style.dark -> Color(0xFFFFB4A7)
            else -> Color(0xFF8F302B)
        }
        base.copy(
            primary = style.accent,
            onPrimary = style.onAccent,
            primaryContainer = selected,
            onPrimaryContainer = style.text,
            secondary = style.selection,
            onSecondary = style.onAccent,
            secondaryContainer = selected,
            onSecondaryContainer = style.text,
            tertiary = style.selection,
            onTertiary = style.onAccent,
            tertiaryContainer = selected,
            onTertiaryContainer = style.text,
            background = style.background,
            onBackground = style.text,
            surface = style.surface,
            onSurface = style.text,
            surfaceVariant = variant,
            onSurfaceVariant = style.mutedText,
            surfaceTint = style.accent,
            surfaceContainer = style.surface,
            surfaceContainerLow = style.background,
            surfaceContainerHigh = variant,
            surfaceContainerHighest = variant,
            inverseSurface = style.text,
            inverseOnSurface = style.background,
            inversePrimary = style.background,
            outline = style.outline,
            outlineVariant = style.outline.copy(alpha = 0.55f),
            error = error,
            onError = if (style.dark) Color(0xFF27120D) else Color.White,
            errorContainer = lerp(style.surface, error, 0.16f),
            onErrorContainer = style.text
        )
    }
    val shapes = remember(style) {
        when (style) {
            AppThemeStyle.ARKNIGHTS -> Shapes(
                small = CutCornerShape(topEnd = 6.dp),
                medium = CutCornerShape(topEnd = 9.dp),
                large = CutCornerShape(topEnd = 12.dp)
            )
            AppThemeStyle.ZENLESS -> Shapes(
                small = RoundedCornerShape(12.dp),
                medium = RoundedCornerShape(16.dp),
                large = RoundedCornerShape(22.dp)
            )
            AppThemeStyle.STAR_RAIL -> Shapes(
                small = RoundedCornerShape(10.dp),
                medium = RoundedCornerShape(14.dp),
                large = RoundedCornerShape(22.dp)
            )
            AppThemeStyle.WUTHERING -> Shapes(
                small = RoundedCornerShape(6.dp),
                medium = RoundedCornerShape(9.dp),
                large = RoundedCornerShape(13.dp)
            )
            AppThemeStyle.GENSHIN -> Shapes(
                small = RoundedCornerShape(8.dp),
                medium = RoundedCornerShape(12.dp),
                large = RoundedCornerShape(16.dp)
            )
        }
    }

    CompositionLocalProvider(LocalAppThemeStyle provides style) {
        MaterialTheme(colorScheme = colors, shapes = shapes, content = content)
    }
}