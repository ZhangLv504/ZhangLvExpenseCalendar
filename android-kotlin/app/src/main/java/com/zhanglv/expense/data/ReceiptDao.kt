package com.zhanglv.expense.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReceiptDao {

    @Query("SELECT * FROM tx_attachments WHERE transaction_id = :transactionId ORDER BY created_ms ASC, id ASC")
    fun observeByTransaction(transactionId: Long): Flow<List<ReceiptEntity>>

    @Query("SELECT * FROM tx_attachments WHERE transaction_id = :transactionId ORDER BY created_ms ASC, id ASC")
    suspend fun getByTransactionOnce(transactionId: Long): List<ReceiptEntity>

    @Insert
    suspend fun insert(entity: ReceiptEntity): Long

    @Insert
    suspend fun insertAll(items: List<ReceiptEntity>)

    @Query("DELETE FROM tx_attachments WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM tx_attachments WHERE transaction_id = :transactionId")
    suspend fun deleteByTransaction(transactionId: Long): Int

    @Query("SELECT * FROM tx_attachments ORDER BY id ASC")
    suspend fun getAllOnce(): List<ReceiptEntity>

    @Query("DELETE FROM tx_attachments")
    suspend fun deleteAll()
}
