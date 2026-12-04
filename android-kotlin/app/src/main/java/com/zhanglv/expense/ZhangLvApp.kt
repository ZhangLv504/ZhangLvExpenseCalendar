package com.zhanglv.expense

import android.app.Application
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ZhangLvApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // 启动自检日志：确认建库与内置分类播种结果
        appScope.launch {
            runCatching {
                val categories = container.repository.categoryCount()
                val transactions = container.repository.transactionCount()
                Log.i(TAG, "账本就绪：分类 $categories 条，账目 $transactions 条")
            }.onFailure { error ->
                Log.e(TAG, "账本初始化失败", error)
            }
        }
    }

    private companion object {
        const val TAG = "ZhangLv"
    }
}
