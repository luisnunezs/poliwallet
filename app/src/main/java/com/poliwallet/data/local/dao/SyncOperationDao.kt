package com.poliwallet.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.poliwallet.data.local.entity.SyncOperationEntity
import com.poliwallet.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncOperationDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: SyncOperationEntity)

    @Query("SELECT COUNT(*) FROM sync_operations WHERE status IN ('PENDING', 'FAILED_RETRYABLE')")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM sync_operations WHERE status = :status ORDER BY created_at ASC")
    suspend fun getByStatus(status: SyncStatus): List<SyncOperationEntity>

    @Query("SELECT * FROM sync_operations ORDER BY created_at ASC")
    suspend fun getAll(): List<SyncOperationEntity>
}
