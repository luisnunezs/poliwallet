package com.poliwallet.domain.usecase

import com.poliwallet.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.first
import java.time.Clock
import javax.inject.Inject

/**
 * Borrado lógico de un presupuesto (tombstone): marca `deletedAt`, sube `version` y deja que el
 * repositorio encole la operación DELETE en la outbox dentro de la misma transacción.
 */
class DeleteBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val clock: Clock,
) {

    /** Devuelve `true` si el presupuesto existía y se marcó como eliminado. */
    suspend operator fun invoke(budgetId: String): Boolean {
        val budget = budgetRepository.observeBudget(budgetId).first() ?: return false
        if (budget.deletedAt != null) return false
        val now = clock.instant()
        budgetRepository.save(
            budget.copy(
                deletedAt = now,
                updatedAt = now,
                version = budget.version + 1,
            ),
        )
        return true
    }
}