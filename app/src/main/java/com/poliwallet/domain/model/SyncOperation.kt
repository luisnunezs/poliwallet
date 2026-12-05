package com.poliwallet.domain.model

import java.time.Instant

/** Tipo de entidad referenciada por una operación de la outbox (referencia polimórfica, sin FK). */
enum class SyncEntityType { TRANSACTION, BUDGET, CATEGORY, PAYMENT_METHOD, RECEIPT }

/** Operación a replicar en el servidor. */
enum class SyncOperationType { CREATE, UPDATE, DELETE }

/**
 * Operación pendiente de sincronizar (tabla outbox `sync_operations`, DD-03).
 *
 * @property operationId UUID; sirve como clave de idempotencia en el servidor.
 */
data class SyncOperation(
    val operationId: String,
    val entityType: SyncEntityType,
    val entityId: String,
    val operationType: SyncOperationType,
    val status: SyncStatus,
    val attempts: Int,
    val nextAttemptAt: Instant?,
    val lastError: String?,
    val createdAt: Instant,
)
