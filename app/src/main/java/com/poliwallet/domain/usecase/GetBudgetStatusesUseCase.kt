package com.poliwallet.domain.usecase

import com.poliwallet.domain.model.BudgetStatus
import com.poliwallet.domain.repository.BudgetRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/** Observa todos los presupuestos activos con su estado (gastado, restante, % usado) del periodo vigente. */
class GetBudgetStatusesUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val calculateBudget: CalculateBudgetUseCase,
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<BudgetStatus>> =
        budgetRepository.observeBudgets().flatMapLatest { budgets ->
            if (budgets.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(budgets.map { calculateBudget(it.id) }) { statuses ->
                    statuses.filterNotNull()
                }
            }
        }
}