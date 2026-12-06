package com.zhanglv.expense.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {

    /** 全部私密资产，按创建顺序展示。 */
    @Query("SELECT * FROM assets ORDER BY created_ms ASC, id ASC")
    fun observeAll(): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets WHERE id = :id")
    suspend fun getById(id: Long): AssetEntity?

    @Insert
    suspend fun insert(entity: AssetEntity): Long

    @Update
    suspend fun update(entity: AssetEntity)

    @Query("DELETE FROM assets WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT MAX(updated_ms) FROM assets")
    fun observeLastUpdatedMs(): Flow<Long?>

    @Query("SELECT * FROM assets ORDER BY id ASC")
    suspend fun getAllOnce(): List<AssetEntity>

    @Insert
    suspend fun insertAll(items: List<AssetEntity>)

    @Query("DELETE FROM assets")
    suspend fun deleteAll()
}
