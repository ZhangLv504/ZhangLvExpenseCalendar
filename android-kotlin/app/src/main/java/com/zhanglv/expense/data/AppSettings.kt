package com.zhanglv.expense.data

import android.content.Context
import com.zhanglv.expense.ui.theme.AppThemeStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppSettings(context: Context) {
    private val preferences =
        context.applicationContext.getSharedPreferences("zhanglv_settings", Context.MODE_PRIVATE)

    private val selectedTheme = MutableStateFlow(
        AppThemeStyle.fromId(preferences.getString("theme_style", null))
    )
    val themeStyle = selectedTheme.asStateFlow()

    fun setThemeStyle(style: AppThemeStyle) {
        if (selectedTheme.value == style) return
        preferences.edit().putString("theme_style", style.id).apply()
        selectedTheme.value = style
    }
}
