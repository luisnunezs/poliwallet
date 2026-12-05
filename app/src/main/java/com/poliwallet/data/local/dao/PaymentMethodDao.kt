package com.poliwallet.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.poliwallet.data.local.entity.PaymentMethodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentMethodDao {

    @Upsert
    suspend fun upsertAll(entities: List<PaymentMethodEntity>)

    @Query("SELECT * FROM payment_methods WHERE is_active = 1 ORDER BY name ASC")
    fun observeActive(): Flow<List<PaymentMethodEntity>>

    @Query("SELECT COUNT(*) FROM payment_methods")
    suspend fun count(): Int
}
