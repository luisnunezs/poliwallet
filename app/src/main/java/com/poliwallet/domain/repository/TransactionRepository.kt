package com.poliwallet.domain.repository

import com.poliwallet.domain.calculation.DateRange
import com.poliwallet.domain.model.Transaction
import com.poliwallet.domain.model.TransactionDetail
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de movimientos. La implementación offline-first usa Room como fuente de verdad y registra
 * cada escritura en la outbox dentro de la misma transacción.
 */
interface TransactionRepository {

    /** Movimientos activos (sin `deletedAt`), del más reciente al más antiguo. */
    fun observeTransactionDetails(): Flow<List<TransactionDetail>>

    /** Suma en centavos de los gastos activos dentro de [range]; filtra por categoría si se indica. */
    fun observeExpenseTotal(range: DateRange, categoryId: String?): Flow<Long>

    /** Guarda (inserta o actualiza) el movimiento y su operación outbox en una sola transacción. */
    suspend fun save(transaction: Transaction)
}
