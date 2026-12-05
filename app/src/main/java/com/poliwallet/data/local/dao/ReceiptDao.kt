package com.poliwallet.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.poliwallet.data.local.entity.ReceiptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReceiptDao {

    @Upsert
    suspend fun upsert(entity: ReceiptEntity)

    @Query("SELECT * FROM receipts WHERE transaction_id = :transactionId ORDER BY created_at DESC")
    fun observeByTransaction(transactionId: String): Flow<List<ReceiptEntity>>
}
