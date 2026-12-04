package com.zhanglv.expense.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** 账目查询行（已关联分类名），金额单位：分。 */
data class TransactionRow(
    @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "type") val type: Int,
    @ColumnInfo(name = "amount_cents") val amountCents: Long,
    @ColumnInfo(name = "category_id") val categoryId: Long,
    @ColumnInfo(name = "category_name") val categoryName: String,
    @ColumnInfo(name = "note") val note: String,
    @ColumnInfo(name = "date_epoch_day") val dateEpochDay: Long,
    @ColumnInfo(name = "created_ms") val createdMs: Long
)

@Dao
interface TransactionDao {

    @Query(
        """
        SELECT t.id AS id,
               t.type AS type,
               t.amount_cents AS amount_cents,
               t.category_id AS category_id,
               c.name AS category_name,
               t.note AS note,
               t.date_epoch_day AS date_epoch_day,
               t.created_ms AS created_ms
        FROM transactions t
        INNER JOIN categories c ON c.id = t.category_id
        WHERE t.date_epoch_day BETWEEN :startDay AND :endDay
        ORDER BY t.date_epoch_day DESC, t.created_ms DESC, t.id DESC
        """
    )
    fun observeByMonth(startDay: Long, endDay: Long): Flow<List<TransactionRow>>

    @Query(
        """
        SELECT t.id AS id,
               t.type AS type,
               t.amount_cents AS amount_cents,
               t.category_id AS category_id,
               c.name AS category_name,
               t.note AS note,
               t.date_epoch_day AS date_epoch_day,
               t.created_ms AS created_ms
        FROM transactions t
        INNER JOIN categories c ON c.id = t.category_id
        WHERE t.id = :id
        """
    )
    suspend fun getById(id: Long): TransactionRow?

    @Insert
    suspend fun insert(entity: TransactionEntity): Long

    @Update
    suspend fun update(entity: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE category_id = :categoryId")
    suspend fun countByCategory(categoryId: Long): Int

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun countAll(): Int
}
