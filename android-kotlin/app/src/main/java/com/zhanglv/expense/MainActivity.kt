package com.zhanglv.expense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.zhanglv.expense.ui.home.HomeScreen
import com.zhanglv.expense.ui.theme.ZhangLvTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as ZhangLvApp).container
        setContent {
            ZhangLvTheme {
                HomeScreen(repository = container.repository)
            }
        }
    }
}
