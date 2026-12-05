package com.zhanglv.expense.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 一套风格的字阶角色。全部使用系统字体回退，不引入字体文件：
 * 标题需要衬线时用 [FontFamily.Serif]，正文用 [FontFamily.SansSerif]。
 */
data class ThemeTypographySpec(
    val titleFamily: FontFamily,
    val bodyFamily: FontFamily,
    val titleWeight: FontWeight,
    val bodyWeight: FontWeight = FontWeight.Normal
)

fun ThemeTypographySpec.toTypography(): Typography {
    val base = Typography()
    return base.copy(
        titleLarge = TextStyle(
            fontFamily = titleFamily,
            fontWeight = titleWeight,
            fontSize = 22.sp,
            lineHeight = 28.sp
        ),
        titleMedium = TextStyle(
            fontFamily = titleFamily,
            fontWeight = titleWeight,
            fontSize = 18.sp,
            lineHeight = 24.sp
        ),
        titleSmall = TextStyle(
            fontFamily = titleFamily,
            fontWeight = titleWeight,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = titleFamily,
            fontWeight = titleWeight,
            fontSize = 24.sp,
            lineHeight = 32.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = bodyWeight,
            fontSize = 16.sp,
            lineHeight = 24.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = bodyWeight,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = bodyWeight,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    )
}

/** 金额统一样式：等宽数字，保证列宽稳定、右对齐不参差。 */
val AmountTextStyle: TextStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Medium
)
