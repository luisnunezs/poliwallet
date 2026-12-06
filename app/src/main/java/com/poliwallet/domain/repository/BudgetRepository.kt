package com.poliwallet.domain.repository

import com.poliwallet.domain.model.Budget
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de presupuestos. La implementación offline-first registra cada escritura en la outbox
 * dentro de la misma transacción Room.
 */
interface BudgetRepository {

    /** Presupuestos activos (sin `deletedAt`). */
    fun observeBudgets(): Flow<List<Budget>>

    fun observeBudget(id: String): Flow<Budget?>

    suspend fun save(budget: Budget)
}
