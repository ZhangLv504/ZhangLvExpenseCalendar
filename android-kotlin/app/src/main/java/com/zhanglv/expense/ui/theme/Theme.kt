package com.zhanglv.expense.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 主色沿用现有图标与 QML 配色：稳重蓝绿
private val BrandTeal = Color(0xFF2E7D6B)
private val BrandTealLight = Color(0xFF7FD1BE)
private val BrandTealDark = Color(0xFF005043)

private val LightColors = lightColorScheme(
    primary = BrandTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFD3),
    onPrimaryContainer = BrandTealDark,
    secondary = Color(0xFF4E9A88),
    onSecondary = Color.White
)

private val DarkColors = darkColorScheme(
    primary = BrandTealLight,
    onPrimary = BrandTealDark,
    primaryContainer = BrandTealDark,
    onPrimaryContainer = Color(0xFFB2DFD3),
    secondary = Color(0xFF7FD1BE),
    onSecondary = BrandTealDark
)

@Composable
fun ZhangLvTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
