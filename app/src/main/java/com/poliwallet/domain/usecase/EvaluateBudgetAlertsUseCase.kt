package com.poliwallet.domain.usecase

import com.poliwallet.domain.calculation.BudgetThresholdEvaluator
import com.poliwallet.domain.model.BudgetAlert
import com.poliwallet.domain.notification.BudgetAlertEvaluator
import com.poliwallet.domain.notification.BudgetAlertNotifier
import com.poliwallet.domain.repository.BudgetRepository
import com.poliwallet.domain.repository.CategoryRepository
import com.poliwallet.domain.repository.NotificationEventRepository
import com.poliwallet.domain.repository.NotificationPreferencesRepository
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.LocalTime
import javax.inject.Inject

/**
 * Evalúa los umbrales de los presupuestos afectados por un gasto y notifica sin saturar (D-10).
 *
 * Si las alertas están apagadas, no hay umbrales activos, es horario de silencio o el sistema no
 * permite notificar, no hace nada y NO marca umbrales como avisados: la alerta queda pendiente
 * para el siguiente gasto que la dispare. Al notificar, primero registra los umbrales (RN-08, para
 * no repetir) y después muestra la notificación.
 */
class EvaluateBudgetAlertsUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val calculateBudget: CalculateBudgetUseCase,
    private val categoryRepository: CategoryRepository,
    private val notificationEventRepository: NotificationEventRepository,
    private val preferencesRepository: NotificationPreferencesRepository,
    private val notifier: BudgetAlertNotifier,
    private val clock: Clock,
) : BudgetAlertEvaluator {

    override suspend fun evaluate(categoryId: String?) {
        val preferences = preferencesRepository.preferences.first()
        if (!preferences.budgetAlertsEnabled || preferences.enabledThresholds.isEmpty()) return
        if (preferences.quietHours.isQuiet(LocalTime.now(clock))) return
        if (!notifier.canNotify()) return

        val budgets = budgetRepository.observeBudgets().first().filter { budget ->
            categoryId == null || budget.categoryId == null || budget.categoryId == categoryId
        }

        for (budget in budgets) {
            val status = calculateBudget(budget.id).first() ?: continue
            val periodStart = status.period.start

            val alreadyNotified = notificationEventRepository.getNotifiedThresholds(budget.id, periodStart)
            val crossing = BudgetThresholdEvaluator.evaluate(
                usedPercent = status.usedPercent,
                enabledThresholds = preferences.enabledThresholds,
                alreadyNotified = alreadyNotified,
            ) ?: continue

            val category = budget.categoryId?.let { categoryRepository.getById(it) }
            val alert = BudgetAlert(
                budgetId = budget.id,
                isGeneral = budget.categoryId == null,
                categorySystemKey = category?.systemKey,
                categoryName = category?.name,
                thresholdPercent = crossing.notifyThreshold,
                usedPercent = status.usedPercent,
                spentMinor = status.spentMinor,
                limitMinor = budget.amountMinor,
            )

            notificationEventRepository.markNotified(budget.id, periodStart, crossing.consumedThresholds)
            notifier.notify(alert)
        }
    }
}