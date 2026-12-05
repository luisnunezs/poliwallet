package com.poliwallet.domain.model

import java.time.Instant

/**
 * Movimiento financiero (ingreso o gasto).
 *
 * @property id UUID generado en el dispositivo (DD-03).
 * @property userId dueño; `null` mientras el dato sea local y no exista sesión (fase Auth pendiente).
 * @property amountMinor importe en centavos, siempre > 0 (DD-04). Nunca Double/Float.
 * @property version contador para detectar conflictos en la sincronización.
 * @property deletedAt marca de borrado lógico (tombstone); `null` si el movimiento está activo.
 */
data class Transaction(
    val id: String,
    val userId: String?,
    val type: TransactionType,
    val amountMinor: Long,
    val currency: Currency,
    val categoryId: String,
    val paymentMethodId: String?,
    val universityPlaceId: String?,
    val occurredAt: Instant,
    val description: String?,
    val version: Int,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
    val syncStatus: SyncStatus,
)
