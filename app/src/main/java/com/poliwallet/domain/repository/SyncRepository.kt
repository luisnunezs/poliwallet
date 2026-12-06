package com.poliwallet.domain.repository

import com.poliwallet.domain.model.SyncReport
import kotlinx.coroutines.flow.Flow

/**
 * Sincronización de la cola outbox (`sync_operations`) con la nube (D-06, D-08).
 *
 * - Upserts idempotentes por UUID; una operación SYNCED no se vuelve a ejecutar.
 * - SYNCED solo tras confirmación del servidor; un fallo deja la operación en FAILED_RETRYABLE.
 */
interface SyncRepository {

    /** Número de operaciones en PENDING o FAILED_RETRYABLE. */
    fun observePendingCount(): Flow<Int>

    /** Encola una sincronización (la ejecución real depende de la conectividad). */
    suspend fun requestSync()

    /** Ejecuta la sincronización ahora y devuelve el resultado. */
    suspend fun syncNow(): SyncReport
}
