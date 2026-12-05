package com.poliwallet.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * CONTRATO FUTURO (fase de sincronización: WorkManager + Supabase). Sin implementación en la fase 0/1.
 *
 * Reglas del SDD (D-06, D-08):
 * - El worker procesa `sync_operations` solo con conectividad, de forma reintentable y con backoff.
 * - Upserts idempotentes por `operation_id`; una operación SYNCED no se vuelve a ejecutar.
 * - SYNCED solo tras confirmación del servidor. Los conflictos se detectan con `version`/`updated_at`
 *   (no se aplica "última escritura gana" de forma silenciosa).
 */
interface SyncRepository {

    /** Número de operaciones en PENDING o FAILED_RETRYABLE. */
    fun observePendingCount(): Flow<Int>

    /** Encola una sincronización (la ejecución real depende de la conectividad). */
    suspend fun requestSync()
}
