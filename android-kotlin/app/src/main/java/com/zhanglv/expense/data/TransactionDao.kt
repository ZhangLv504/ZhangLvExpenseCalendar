package com.zhanglv.expense.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** 月度汇总查询结果，金额单位：分。 */
data class MonthSummaryRow(
    @ColumnInfo(name = "income_cents") val incomeCents: Long,
    @ColumnInfo(name = "expense_cents") val expenseCents: Long,
    @ColumnInfo(name = "cnt") val count: Int
)

@Dao
interface TransactionDao {

    /**
     * 指定日期区间（闭区间，epochDay）的收支汇总。
     * 空账本时 SUM 为 NULL，用 COALESCE 归零。
     */
    @Query(
        """
        SELECT
            COALESCE(SUM(CASE WHEN type = 1 THEN amount_cents ELSE 0 END), 0) AS income_cents,
            COALESCE(SUM(CASE WHEN type = 0 THEN amount_cents ELSE 0 END), 0) AS expense_cents,
            COUNT(*) AS cnt
        FROM transactions
        WHERE date_epoch_day BETWEEN :startDay AND :endDay
        """
    )
    fun observeMonthSummary(startDay: Long, endDay: Long): Flow<MonthSummaryRow>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun countAll(): Int
}
