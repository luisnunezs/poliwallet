package com.poliwallet.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.poliwallet.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Upsert
    suspend fun upsert(entity: BudgetEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM budgets WHERE id = :id)")
    suspend fun exists(id: String): Boolean

    @Query("SELECT * FROM budgets WHERE deleted_at IS NULL ORDER BY created_at DESC")
    fun observeActive(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<BudgetEntity?>
}
