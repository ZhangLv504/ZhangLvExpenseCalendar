package com.zhanglv.expense.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    /** 读取预算金额（分）；未设置时 Flow 发射 null。 */
    @Query("SELECT amount_cents FROM budgets WHERE year = :year AND month = :month AND type = :type")
    fun observeAmount(year: Int, month: Int, type: Int): Flow<Long?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BudgetEntity)

    @Query("DELETE FROM budgets WHERE year = :year AND month = :month AND type = :type")
    suspend fun delete(year: Int, month: Int, type: Int)

    @Query("SELECT * FROM budgets ORDER BY year ASC, month ASC, type ASC")
    suspend fun getAllOnce(): List<BudgetEntity>

    @Insert
    suspend fun insertAll(items: List<BudgetEntity>)

    @Query("DELETE FROM budgets")
    suspend fun deleteAll()
}
