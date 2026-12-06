package com.poliwallet.domain.model

/**
 * Estados de sincronización de una operación local (D-06).
 *
 * PENDING → SYNCING → SYNCED | FAILED_RETRYABLE | FAILED_PERMANENT | CONFLICT.
 */
enum class SyncStatus {
    PENDING,
    SYNCING,
    SYNCED,
    FAILED_RETRYABLE,
    FAILED_PERMANENT,
    CONFLICT,
}
