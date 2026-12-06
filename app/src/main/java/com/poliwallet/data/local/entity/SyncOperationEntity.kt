package com.poliwallet.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.poliwallet.domain.model.SyncEntityType
import com.poliwallet.domain.model.SyncOperationType
import com.poliwallet.domain.model.SyncStatus
import java.time.Instant

/**
 * Cola local de sincronización (Outbox, D-03B y D-06).
 * Referencia polimórfica por `entity_type` + `entity_id` (sin FK directa, según SDD).
 */
@Entity(
    tableName = "sync_operations",
    indices = [
        Index(value = ["status", "next_attempt_at"]),
        Index(value = ["entity_type", "entity_id"]),
    ],
)
data class SyncOperationEntity(
    @PrimaryKey
    @ColumnInfo(name = "operation_id")
    val operationId: String,
    @ColumnInfo(name = "entity_type")
    val entityType: SyncEntityType,
    @ColumnInfo(name = "entity_id")
    val entityId: String,
    @ColumnInfo(name = "operation_type")
    val operationType: SyncOperationType,
    @ColumnInfo(name = "status")
    val status: SyncStatus,
    @ColumnInfo(name = "attempts")
    val attempts: Int,
    @ColumnInfo(name = "next_attempt_at")
    val nextAttemptAt: Instant?,
    @ColumnInfo(name = "last_error")
    val lastError: String?,
    @ColumnInfo(name = "created_at")
    val createdAt: Instant,
)
