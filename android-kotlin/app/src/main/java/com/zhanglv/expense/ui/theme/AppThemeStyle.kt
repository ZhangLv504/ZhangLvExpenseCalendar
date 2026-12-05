package com.zhanglv.expense.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * 五套可选主题风格。每套的色板、形状与字阶都来自对应的风格 skill：
 * 明日方舟（工业档案）、崩坏：星穹铁道（星际观测）、绝区零（街头拼贴）、
 * 鸣潮（冷雾与声纹）、原神（旅途手记）。默认使用绝区零。
 */
enum class AppThemeStyle(
    val id: String,
    val displayName: String,
    val tagline: String,
    val palette: ThemePalette,
    val metrics: ThemeMetrics,
    val typography: ThemeTypographySpec
) {

    ARKNIGHTS(
        id = "arknights",
        displayName = "明日方舟",
        tagline = "工业档案",
        palette = ThemePalette(
            background = Color(0xFF12171C),
            surface = Color(0xFF202932),
            onSurface = Color(0xFFF2F5F7),
            onSurfaceVariant = Color(0xFFB5C0CA),
            primary = Color(0xFFFFC66D),
            onPrimary = Color(0xFF161A1E),
            outline = Color(0xFF7F8D99),
            error = Color(0xFFFF9C92),
            primaryPressed = Color(0xFFD99A48),
            accent = Color(0xFF80D8F4)
        ),
        metrics = ThemeMetrics(
            spacingUnit = 4.dp,
            contentPadding = 14.dp,
            buttonHeight = 48.dp,
            buttonShape = ButtonShape.CUT_CORNER,
            buttonCut = 6.dp,
            buttonBorder = 0.dp,
            cardRadius = 2.dp,
            cardCut = 6.dp,
            chipRadius = 2.dp,
            borderWidth = 1.dp,
            pressScale = 1f,
            chipStyle = ChipStyle.SIDE_BAR,
            headerStyle = HeaderStyle.RULE,
            headerDivider = true
        ),
        typography = ThemeTypographySpec(
            titleFamily = FontFamily.SansSerif,
            bodyFamily = FontFamily.SansSerif,
            titleWeight = FontWeight.Bold
        )
    ),

    STAR_RAIL(
        id = "star_rail",
        displayName = "崩坏：星穹铁道",
        tagline = "星际观测",
        palette = ThemePalette(
            background = Color(0xFF0E1729),
            surface = Color(0xFF1A2841),
            onSurface = Color(0xFFF5F1E8),
            onSurfaceVariant = Color(0xFFB8C3D7),
            primary = Color(0xFFE9C888),
            onPrimary = Color(0xFF172137),
            outline = Color(0xFF7E90AD),
            error = Color(0xFFFFAAA9),
            primaryPressed = Color(0xFFC7A05D),
            accent = Color(0xFF79C9BB)
        ),
        metrics = ThemeMetrics(
            spacingUnit = 8.dp,
            contentPadding = 18.dp,
            buttonHeight = 48.dp,
            buttonShape = ButtonShape.CAPSULE,
            buttonCut = 0.dp,
            buttonBorder = 0.dp,
            cardRadius = 8.dp,
            cardCut = 0.dp,
            chipRadius = 8.dp,
            borderWidth = 1.dp,
            pressScale = 1f,
            chipStyle = ChipStyle.ARC_NODE,
            headerStyle = HeaderStyle.TICK,
            headerDivider = false
        ),
        typography = ThemeTypographySpec(
            titleFamily = FontFamily.Serif,
            bodyFamily = FontFamily.SansSerif,
            titleWeight = FontWeight.Medium
        )
    ),

    ZENLESS(
        id = "zenless",
        displayName = "绝区零",
        tagline = "街头拼贴",
        palette = ThemePalette(
            background = Color(0xFF171519),
            surface = Color(0xFF26242B),
            onSurface = Color(0xFFFCF7F1),
            onSurfaceVariant = Color(0xFFC6BEC8),
            primary = Color(0xFFDCFB58),
            onPrimary = Color(0xFF1B1C13),
            outline = Color(0xFF8B8298),
            error = Color(0xFFFF9DAC),
            primaryPressed = Color(0xFFBCCF39),
            accent = derivedAccent(Color(0xFFDCFB58))
        ),
        metrics = ThemeMetrics(
            spacingUnit = 4.dp,
            contentPadding = 14.dp,
            buttonHeight = 52.dp,
            buttonShape = ButtonShape.CUT_CORNER,
            buttonCut = 14.dp,
            buttonBorder = 2.dp,
            cardRadius = 4.dp,
            cardCut = 10.dp,
            chipRadius = 2.dp,
            borderWidth = 2.dp,
            pressScale = 0.98f,
            chipStyle = ChipStyle.STICKER,
            headerStyle = HeaderStyle.BLOCK,
            headerDivider = false
        ),
        typography = ThemeTypographySpec(
            titleFamily = FontFamily.SansSerif,
            bodyFamily = FontFamily.SansSerif,
            titleWeight = FontWeight.Black
        )
    ),

    WUTHERING(
        id = "wuthering",
        displayName = "鸣潮",
        tagline = "冷雾与声纹",
        palette = ThemePalette(
            background = Color(0xFFE6ECEE),
            surface = Color(0xFFF6F9F9),
            onSurface = Color(0xFF17232A),
            onSurfaceVariant = Color(0xFF42555B),
            primary = Color(0xFF0C5F58),
            onPrimary = Color(0xFFFFFFFF),
            outline = Color(0xFF65797C),
            error = Color(0xFF963A45),
            primaryPressed = Color(0xFF084D48),
            accent = derivedAccent(Color(0xFF0C5F58))
        ),
        metrics = ThemeMetrics(
            spacingUnit = 4.dp,
            contentPadding = 14.dp,
            buttonHeight = 48.dp,
            buttonShape = ButtonShape.ROUNDED,
            buttonCut = 6.dp,
            buttonBorder = 0.dp,
            cardRadius = 6.dp,
            cardCut = 0.dp,
            chipRadius = 6.dp,
            borderWidth = 1.dp,
            pressScale = 1f,
            chipStyle = ChipStyle.UNDERLINE,
            headerStyle = HeaderStyle.MIST,
            headerDivider = false
        ),
        typography = ThemeTypographySpec(
            titleFamily = FontFamily.SansSerif,
            bodyFamily = FontFamily.SansSerif,
            titleWeight = FontWeight.Medium
        )
    ),

    GENSHIN(
        id = "genshin",
        displayName = "原神",
        tagline = "旅途手记",
        palette = ThemePalette(
            background = Color(0xFFF2EBDD),
            surface = Color(0xFFFFF9ED),
            onSurface = Color(0xFF272A22),
            onSurfaceVariant = Color(0xFF514D3F),
            primary = Color(0xFF2F614C),
            onPrimary = Color(0xFFFFF9ED),
            outline = Color(0xFF7B715C),
            error = Color(0xFF963C2B),
            primaryPressed = Color(0xFF254B3B),
            accent = derivedAccent(Color(0xFF2F614C))
        ),
        metrics = ThemeMetrics(
            spacingUnit = 4.dp,
            contentPadding = 14.dp,
            buttonHeight = 48.dp,
            buttonShape = ButtonShape.ROUNDED,
            buttonCut = 12.dp,
            buttonBorder = 0.dp,
            cardRadius = 12.dp,
            cardCut = 0.dp,
            chipRadius = 10.dp,
            borderWidth = 1.dp,
            pressScale = 1f,
            chipStyle = ChipStyle.BOOKMARK,
            headerStyle = HeaderStyle.CHAPTER,
            headerDivider = true
        ),
        typography = ThemeTypographySpec(
            titleFamily = FontFamily.Serif,
            bodyFamily = FontFamily.SansSerif,
            titleWeight = FontWeight.Medium
        )
    );

    companion object {
        /** 默认风格：绝区零。 */
        val DEFAULT: AppThemeStyle = ZENLESS

        fun fromId(id: String?): AppThemeStyle = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
