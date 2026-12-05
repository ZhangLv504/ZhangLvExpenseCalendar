package com.zhanglv.expense.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppThemeStyle(
    val id: String,
    val displayName: String,
    val description: String,
    val dark: Boolean,
    val background: Color,
    val surface: Color,
    val text: Color,
    val mutedText: Color,
    val accent: Color,
    val onAccent: Color,
    val outline: Color,
    val selection: Color = accent
) {
    ARKNIGHTS(
        "arknights", "明日方舟", "工业档案", true,
        Color(0xFF12171C), Color(0xFF202932), Color(0xFFF2F5F7), Color(0xFFB5C0CA),
        Color(0xFFFFC66D), Color(0xFF161A1E), Color(0xFF7F8D99), Color(0xFF80D8F4)
    ),
    STAR_RAIL(
        "star_rail", "崩铁", "星际观测", true,
        Color(0xFF0E1729), Color(0xFF1A2841), Color(0xFFF5F1E8), Color(0xFFB8C3D7),
        Color(0xFFE9C888), Color(0xFF172137), Color(0xFF7E90AD)
    ),
    ZENLESS(
        "zenless", "绝区零", "新艾利都 · 潮流机能", true,
        Color(0xFF0C0C0F), Color(0xFF1A1A1F), Color(0xFFF6F7F9), Color(0xFF9496A1),
        Color(0xFFD8FA00), Color(0xFF0A0A0C), Color(0xFF3E3E48), Color(0xFFFF6600)
    ),
    WUTHERING(
        "wuthering", "鸣潮", "冷雾与声纹", false,
        Color(0xFFE6ECEE), Color(0xFFF6F9F9), Color(0xFF17232A), Color(0xFF42555B),
        Color(0xFF0C5F58), Color.White, Color(0xFF65797C)
    ),
    GENSHIN(
        "genshin", "原神", "旅途手记", false,
        Color(0xFFF2EBDD), Color(0xFFFFF9ED), Color(0xFF272A22), Color(0xFF514D3F),
        Color(0xFF2F614C), Color(0xFFFFF9ED), Color(0xFF7B715C)
    );

    companion object {
        val DEFAULT = ZENLESS

        fun fromId(id: String?): AppThemeStyle = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
