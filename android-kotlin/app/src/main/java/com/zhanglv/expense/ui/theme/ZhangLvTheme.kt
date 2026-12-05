package com.zhanglv.expense.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalThemeStyle = staticCompositionLocalOf { AppThemeStyle.DEFAULT }
val LocalThemePalette = staticCompositionLocalOf { AppThemeStyle.DEFAULT.palette }
val LocalThemeMetrics = staticCompositionLocalOf { AppThemeStyle.DEFAULT.metrics }

/**
 * 装饰层开关（页头拼贴、轨道、声纹、山脊线等）。
 * 仅用于验收「关掉装饰后主任务仍可完成」，不作为用户设置项。
 */
val LocalDecorEnabled = staticCompositionLocalOf { true }

/**
 * 应用主题：把所选风格的色板、形状与字阶映射到 Material3 角色。
 * 明暗由风格自身决定，不跟随系统深浅色。
 */
@Composable
fun ZhangLvTheme(
    style: AppThemeStyle = AppThemeStyle.DEFAULT,
    decorEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalThemeStyle provides style,
        LocalThemePalette provides style.palette,
        LocalThemeMetrics provides style.metrics,
        LocalDecorEnabled provides decorEnabled
    ) {
        MaterialTheme(
            colorScheme = style.palette.toColorScheme(),
            typography = style.typography.toTypography(),
            shapes = style.metrics.toShapes(),
            content = content
        )
    }
}
