package com.poliwallet.data.mapper

import com.poliwallet.data.local.entity.SyncOperationEntity
import com.poliwallet.domain.model.SyncOperation

fun SyncOperationEntity.toDomain(): SyncOperation = SyncOperation(
    operationId = operationId,
    entityType = entityType,
    entityId = entityId,
    operationType = operationType,
    status = status,
    attempts = attempts,
    nextAttemptAt = nextAttemptAt,
    lastError = lastError,
    createdAt = createdAt,
)
