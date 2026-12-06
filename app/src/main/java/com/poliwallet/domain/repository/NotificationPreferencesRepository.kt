package com.poliwallet.domain.repository

import com.poliwallet.domain.model.NotificationPreferences
import com.poliwallet.domain.model.QuietHours
import kotlinx.coroutines.flow.Flow

/** Preferencias locales de notificación (D-10). Separadas del cálculo de presupuesto. */
interface NotificationPreferencesRepository {

    val preferences: Flow<NotificationPreferences>

    suspend fun setBudgetAlertsEnabled(enabled: Boolean)

    /** Reemplaza los umbrales activos. Los valores fuera de 1..100 se descartan. */
    suspend fun setEnabledThresholds(thresholds: Set<Int>)

    suspend fun setQuietHours(quietHours: QuietHours)
}