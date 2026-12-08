package com.zhanglv.expense

import android.content.Context
import com.zhanglv.expense.data.AppSettings
import com.zhanglv.expense.data.LedgerDatabase
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.data.VoiceSettings
import com.zhanglv.expense.speech.CloudVoiceService
import com.zhanglv.expense.speech.VoiceDraftHolder

/** 手写依赖容器：应用内唯一的对象装配点。 */
class AppContainer(context: Context) {

    val settings = AppSettings(context)
    val voiceSettings = VoiceSettings(context)
    val voiceDraftHolder = VoiceDraftHolder()
    val cloudVoiceService = CloudVoiceService()
    val database: LedgerDatabase = LedgerDatabase.build(context.applicationContext)

    val repository: LedgerRepository = LedgerRepository(
        db = database,
        categoryDao = database.categoryDao(),
        transactionDao = database.transactionDao(),
        budgetDao = database.budgetDao(),
        assetDao = database.assetDao()
    )
}
