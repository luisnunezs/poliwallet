package com.poliwallet.domain.repository

import java.time.LocalDate

/**
 * Registro de umbrales ya notificados por presupuesto y periodo (DD-07, RN-08).
 * Evita avisar dos veces el mismo umbral dentro de un mismo periodo.
 */
interface NotificationEventRepository {

    /** Umbrales (porcentaje) ya notificados para el presupuesto en el periodo que inicia en [periodStart]. */
    suspend fun getNotifiedThresholds(budgetId: String, periodStart: LocalDate): Set<Int>

    /** Registra [thresholds] como notificados. Es idempotente: repetir un umbral no duplica el registro. */
    suspend fun markNotified(budgetId: String, periodStart: LocalDate, thresholds: Set<Int>)
}