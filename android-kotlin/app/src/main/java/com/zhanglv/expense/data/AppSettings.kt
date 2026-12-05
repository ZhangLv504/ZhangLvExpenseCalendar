package com.zhanglv.expense.data

import android.content.Context
import com.zhanglv.expense.ui.theme.AppThemeStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 应用设置：目前只有主题风格，使用 SharedPreferences 持久化（不引入额外依赖）。 */
class AppSettings(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeStyle = MutableStateFlow(
        AppThemeStyle.fromId(prefs.getString(KEY_THEME_STYLE, null))
    )

    /** 当前主题风格；切换后立即发射，界面即时换肤。 */
    val themeStyle: StateFlow<AppThemeStyle> = _themeStyle.asStateFlow()

    fun setThemeStyle(style: AppThemeStyle) {
        if (_themeStyle.value == style) return
        prefs.edit().putString(KEY_THEME_STYLE, style.id).apply()
        _themeStyle.value = style
    }

    private companion object {
        const val PREFS_NAME = "zhanglv_settings"
        const val KEY_THEME_STYLE = "theme_style"
    }
}
