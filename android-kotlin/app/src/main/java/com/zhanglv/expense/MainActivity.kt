package com.zhanglv.expense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zhanglv.expense.ui.category.CategoryScreen
import com.zhanglv.expense.ui.edit.EditScreen
import com.zhanglv.expense.ui.edit.NEW_RECORD_ID
import com.zhanglv.expense.ui.home.HomeScreen
import com.zhanglv.expense.ui.theme.ZhangLvTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as ZhangLvApp).container.repository

        setContent {
            ZhangLvTheme {
                val navController = rememberNavController()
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
                            onManageCategories = { navController.navigate(Route.CATEGORIES) }
                        )
                    }
                    composable(
                        route = "${Route.EDIT}/{recordId}",
                        arguments = listOf(navArgument("recordId") { type = NavType.LongType })
                    ) { entry ->
                        val recordId = entry.arguments?.getLong("recordId") ?: NEW_RECORD_ID
                        EditScreen(
                            repository = repository,
                            recordId = recordId,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Route.CATEGORIES) {
                        CategoryScreen(
                            repository = repository,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    private object Route {
        const val HOME = "home"
        const val EDIT = "edit"
        const val CATEGORIES = "categories"
    }
}
