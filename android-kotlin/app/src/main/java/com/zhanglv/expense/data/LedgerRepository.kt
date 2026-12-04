package com.zhanglv.expense.data

import com.zhanglv.expense.domain.DateUtil
import com.zhanglv.expense.domain.MonthSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** 账本数据访问入口：UI 只经由它读写 SQLite。 */
class LedgerRepository(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao
) {

    /** 指定年月的收支汇总，金额单位：分。 */
    fun monthSummary(year: Int, month: Int): Flow<MonthSummary> {
        val startDay = DateUtil.toEpochDay(DateUtil.monthStart(year, month))
        val endDay = DateUtil.toEpochDay(DateUtil.monthEnd(year, month))
        return transactionDao.observeMonthSummary(startDay, endDay).map { row ->
            MonthSummary(
                incomeCents = row.incomeCents,
                expenseCents = row.expenseCents,
                count = row.count
            )
        }
    }

    suspend fun categoryCount(): Int = categoryDao.countAll()

    suspend fun transactionCount(): Int = transactionDao.countAll()
}
