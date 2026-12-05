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

/** 分类月度汇总行，金额单位：分。 */
data class CategoryStatRow(
    @ColumnInfo(name = "category") val category: String,
    @ColumnInfo(name = "total_cents") val totalCents: Long,
    @ColumnInfo(name = "cnt") val count: Int
)

/** 区间内按日返回的轻量行，供多月趋势与图表使用。 */
data class RangeRow(
    @ColumnInfo(name = "date_epoch_day") val dateEpochDay: Long,
    @ColumnInfo(name = "type") val type: Int,
    @ColumnInfo(name = "amount_cents") val amountCents: Long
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

    /**
     * 带筛选的月度查询：type 传 -1 表示全部类型；keyword 为空串表示不筛选，
     * 非空时在分类名与备注中做包含匹配（通配符已在调用方转义，ESCAPE '\'）。
     */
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
          AND (:type = -1 OR t.type = :type)
          AND (:keyword = '' OR c.name LIKE :keyword ESCAPE '\' OR t.note LIKE :keyword ESCAPE '\')
        ORDER BY t.date_epoch_day DESC, t.created_ms DESC, t.id DESC
        """
    )
    fun observeByMonthFiltered(
        startDay: Long,
        endDay: Long,
        type: Int,
        keyword: String
    ): Flow<List<TransactionRow>>

    /** 日期区间内的轻量行（仅日期/类型/金额），用于多月趋势聚合。 */
    @Query(
        """
        SELECT date_epoch_day, type, amount_cents
        FROM transactions
        WHERE date_epoch_day BETWEEN :startDay AND :endDay
        """
    )
    fun observeRange(startDay: Long, endDay: Long): Flow<List<RangeRow>>

    /** 一次性读取指定区间的账目（含分类名），供 CSV 导出。 */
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
        ORDER BY t.date_epoch_day ASC, t.created_ms ASC, t.id ASC
        """
    )
    suspend fun queryRange(startDay: Long, endDay: Long): List<TransactionRow>

    /** 指定类型、指定区间的分类汇总，按合计金额降序、分类名升序。 */
    @Query(
        """
        SELECT c.name AS category,
               SUM(t.amount_cents) AS total_cents,
               COUNT(*) AS cnt
        FROM transactions t
        INNER JOIN categories c ON c.id = t.category_id
        WHERE t.type = :type AND t.date_epoch_day BETWEEN :startDay AND :endDay
        GROUP BY t.category_id, c.name
        ORDER BY total_cents DESC, category ASC
        """
    )
    fun observeCategoryStats(
        type: Int,
        startDay: Long,
        endDay: Long
    ): Flow<List<CategoryStatRow>>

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

    @Query("SELECT * FROM transactions ORDER BY id ASC")
    suspend fun getAllOnce(): List<TransactionEntity>

    @Insert
    suspend fun insertAll(items: List<TransactionEntity>)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}
