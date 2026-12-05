package com.zhanglv.expense.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    /** 指定类型的全部分类（内置在前，自定义在后）。 */
    @Query("SELECT * FROM categories WHERE type = :type ORDER BY builtin DESC, sort_order ASC, id ASC")
    fun observeByType(type: Int): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): CategoryEntity?

    @Query("SELECT * FROM categories WHERE type = :type AND name = :name")
    suspend fun findByName(type: Int, name: String): CategoryEntity?

    @Insert
    suspend fun insert(entity: CategoryEntity): Long

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT COALESCE(MAX(sort_order), -1) FROM categories WHERE type = :type")
    suspend fun maxSortOrder(type: Int): Int

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countAll(): Int

    @Query("SELECT * FROM categories ORDER BY type ASC, sort_order ASC, id ASC")
    suspend fun getAllOnce(): List<CategoryEntity>

    @Insert
    suspend fun insertAll(items: List<CategoryEntity>)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}
