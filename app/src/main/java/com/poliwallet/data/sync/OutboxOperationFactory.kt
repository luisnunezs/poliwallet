package com.poliwallet.data.sync

import com.poliwallet.data.local.entity.SyncOperationEntity
import com.poliwallet.domain.common.IdGenerator
import com.poliwallet.domain.model.SyncEntityType
import com.poliwallet.domain.model.SyncOperationType
import com.poliwallet.domain.model.SyncStatus
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton

/** Crea operaciones PENDING para la tabla outbox `sync_operations` (DD-03, D-06). */
@Singleton
class OutboxOperationFactory @Inject constructor(
    private val idGenerator: IdGenerator,
    private val clock: Clock,
) {
    fun create(
        entityType: SyncEntityType,
        entityId: String,
        operationType: SyncOperationType,
    ): SyncOperationEntity = SyncOperationEntity(
        operationId = idGenerator.newId(),
        entityType = entityType,
        entityId = entityId,
        operationType = operationType,
        status = SyncStatus.PENDING,
        attempts = 0,
        nextAttemptAt = null,
        lastError = null,
        createdAt = clock.instant(),
    )
}
