package com.zhanglv.expense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zhanglv.expense.domain.VoiceDraftBatch
import com.zhanglv.expense.ui.backup.BackupScreen
import com.zhanglv.expense.ui.calendar.CalendarScreen
import com.zhanglv.expense.ui.category.CategoryScreen
import com.zhanglv.expense.ui.charts.ChartsScreen
import com.zhanglv.expense.ui.edit.EditScreen
import com.zhanglv.expense.ui.edit.NEW_RECORD_ID
import com.zhanglv.expense.ui.home.HomeScreen
import com.zhanglv.expense.ui.stats.StatsScreen
import com.zhanglv.expense.ui.theme.AppThemeStyle
import com.zhanglv.expense.ui.theme.ThemeScreen
import com.zhanglv.expense.ui.theme.ZhangLvTheme
import com.zhanglv.expense.ui.voice.VoiceBatchScreen
import com.zhanglv.expense.ui.voice.VoiceSettingsScreen
import com.zhanglv.expense.ui.voice.VoiceUsageScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as ZhangLvApp).container
        val repository = container.repository
        val settings = container.settings
        val voiceSettings = container.voiceSettings
        val voiceDraftHolder = container.voiceDraftHolder
        val voiceExpenseService = container.voiceExpenseService
        val receiptStore = container.receiptStore

        setContent {
            val themeStyle by settings.themeStyle.collectAsStateWithLifecycle()
            SideEffect { applySystemBarColors(themeStyle) }
            ZhangLvTheme(themeStyle) {
                val navController = rememberNavController()
                val reviewVoiceBatch: (VoiceDraftBatch) -> Unit = { batch ->
                    voiceDraftHolder.submit(batch)
                    navController.navigate(Route.VOICE_BATCH)
                }
                NavHost(navController = navController, startDestination = Route.HOME) {
                    composable(Route.HOME) {
                        HomeScreen(
                            repository = repository,
                            onAddRecord = {
                                navController.navigate("${Route.EDIT}/$NEW_RECORD_ID")
                            },
                            onEditRecord = { id ->
                                navController.navigate("${Route.EDIT}/$id")
                            },
                            onManageCategories = { navController.navigate(Route.CATEGORIES) },
                            onOpenBackup = { navController.navigate(Route.BACKUP) },
                            onOpenTheme = { navController.navigate(Route.THEME) },
                            onOpenCalendar = { year, month ->
                                navController.navigate("${Route.CALENDAR}/$year/$month")
                            },
                            onOpenStats = { year, month ->
                                navController.navigate("${Route.STATS}/$year/$month")
                            },
                            voiceSettings = voiceSettings,
                            onVoiceDraftsReady = { batch ->
                                if (batch.drafts.size == 1) {
                                    voiceDraftHolder.submit(batch)
                                    navController.navigate("${Route.EDIT}/$NEW_RECORD_ID")
                                } else {
                                    reviewVoiceBatch(batch)
                                }
                            },
                            voiceExpenseService = voiceExpenseService,
                            onOpenVoiceSettings = { navController.navigate(Route.VOICE_SETTINGS) }
                        )
                    }
                    composable(
                        route = "${Route.EDIT}/{recordId}",
                        arguments = listOf(navArgument("recordId") { type = NavType.LongType })
                    ) { entry ->
                        val recordId = entry.arguments?.getLong("recordId") ?: NEW_RECORD_ID
                        EditScreen(
                            repository = repository,
                            receiptStore = receiptStore,
                            recordId = recordId,
                            onBack = { navController.popBackStack() },
                            voiceSettings = voiceSettings,
                            voiceDraftHolder = voiceDraftHolder,
                            voiceExpenseService = voiceExpenseService,
                            onReviewVoiceBatch = reviewVoiceBatch,
                            onOpenVoiceSettings = { navController.navigate(Route.VOICE_SETTINGS) }
                        )
                    }
                    composable(Route.VOICE_SETTINGS) {
                        VoiceSettingsScreen(
                            voiceSettings = voiceSettings,
                            voiceExpenseService = voiceExpenseService,
                            onOpenUsage = { navController.navigate(Route.VOICE_USAGE) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Route.VOICE_USAGE) {
                        VoiceUsageScreen(
                            history = voiceSettings.usageHistory,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Route.VOICE_BATCH) {
                        VoiceBatchScreen(
                            repository = repository,
                            draftHolder = voiceDraftHolder,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Route.CATEGORIES) {
                        CategoryScreen(
                            repository = repository,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Route.BACKUP) {
                        BackupScreen(
                            repository = repository,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Route.THEME) {
                        ThemeScreen(
                            current = themeStyle,
                            onSelect = settings::setThemeStyle,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = "${Route.STATS}/{year}/{month}",
                        arguments = listOf(
                            navArgument("year") { type = NavType.IntType },
                            navArgument("month") { type = NavType.IntType }
                        )
                    ) { entry ->
                        StatsScreen(
                            repository = repository,
                            year = entry.arguments?.getInt("year") ?: 0,
                            month = entry.arguments?.getInt("month") ?: 0,
                            onBack = { navController.popBackStack() },
                            onOpenCharts = {
                                val y = entry.arguments?.getInt("year") ?: 0
                                val m = entry.arguments?.getInt("month") ?: 0
                                navController.navigate("${Route.CHARTS}/$y/$m")
                            }
                        )
                    }
                    composable(
                        route = "${Route.CHARTS}/{year}/{month}",
                        arguments = listOf(
                            navArgument("year") { type = NavType.IntType },
                            navArgument("month") { type = NavType.IntType }
                        )
                    ) { entry ->
                        ChartsScreen(
                            repository = repository,
                            year = entry.arguments?.getInt("year") ?: 0,
                            month = entry.arguments?.getInt("month") ?: 0,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = "${Route.CALENDAR}/{year}/{month}",
                        arguments = listOf(
                            navArgument("year") { type = NavType.IntType },
                            navArgument("month") { type = NavType.IntType }
                        )
                    ) { entry ->
                        CalendarScreen(
                            repository = repository,
                            year = entry.arguments?.getInt("year") ?: 0,
                            month = entry.arguments?.getInt("month") ?: 0,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun applySystemBarColors(style: AppThemeStyle) {
        window.statusBarColor = style.background.toArgb()
        window.navigationBarColor = style.background.toArgb()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !style.dark
            isAppearanceLightNavigationBars = !style.dark
        }
    }

    private object Route {
        const val HOME = "home"
        const val EDIT = "edit"
        const val CATEGORIES = "categories"
        const val BACKUP = "backup"
        const val THEME = "theme"
        const val STATS = "stats"
        const val CHARTS = "charts"
        const val CALENDAR = "calendar"
        const val VOICE_SETTINGS = "voice_settings"
        const val VOICE_USAGE = "voice_usage"
        const val VOICE_BATCH = "voice_batch"
    }
}
