package com.poliwallet.domain.usecase

import com.poliwallet.domain.calculation.BudgetThresholdEvaluator
import com.poliwallet.domain.model.NotificationPreferences
import com.poliwallet.domain.model.QuietHours
import com.poliwallet.domain.repository.NotificationPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observa las preferencias de notificación (D-10). */
class GetNotificationPreferencesUseCase @Inject constructor(
    private val repository: NotificationPreferencesRepository,
) {
    operator fun invoke(): Flow<NotificationPreferences> = repository.preferences
}

/** Activa o desactiva las alertas de presupuesto (opt-in). */
class SetBudgetAlertsEnabledUseCase @Inject constructor(
    private val repository: NotificationPreferencesRepository,
) {
    suspend operator fun invoke(enabled: Boolean) {
        repository.setBudgetAlertsEnabled(enabled)
    }
}

/** Guarda los umbrales activos; descarta los valores fuera de 1..100. */
class SetAlertThresholdsUseCase @Inject constructor(
    private val repository: NotificationPreferencesRepository,
) {
    suspend operator fun invoke(thresholds: Set<Int>) {
        val valid = thresholds
            .filter { it in BudgetThresholdEvaluator.MIN_THRESHOLD..BudgetThresholdEvaluator.MAX_THRESHOLD }
            .toSet()
        repository.setEnabledThresholds(valid)
    }
}

/** Guarda el horario de silencio. */
class SetQuietHoursUseCase @Inject constructor(
    private val repository: NotificationPreferencesRepository,
) {
    suspend operator fun invoke(quietHours: QuietHours) {
        repository.setQuietHours(quietHours)
    }
}