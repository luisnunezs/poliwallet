package com.poliwallet.domain.usecase

import com.poliwallet.domain.calculation.BudgetCalculator
import com.poliwallet.domain.calculation.BudgetPeriodResolver
import com.poliwallet.domain.model.BudgetStatus
import com.poliwallet.domain.repository.BudgetRepository
import com.poliwallet.domain.repository.TransactionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/**
 * Calcula de forma reactiva el estado (gastado, restante, % usado) de un presupuesto en su periodo
 * vigente. Semanal = de lunes a domingo; mensual = mes calendario; personalizado = sus fechas.
 */
class CalculateBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository,
    private val clock: Clock,
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(budgetId: String, today: LocalDate = LocalDate.now(clock)): Flow<BudgetStatus?> =
        budgetRepository.observeBudget(budgetId).flatMapLatest { budget ->
            if (budget == null || budget.deletedAt != null) {
                flowOf(null)
            } else {
                val period = BudgetPeriodResolver.resolve(budget, today)
                transactionRepository.observeExpenseTotal(period, budget.categoryId)
                    .map { spent -> BudgetCalculator.calculate(budget, spent, period) }
            }
        }
}
