package com.poliwallet.domain.usecase

import com.poliwallet.domain.model.TransactionDetail
import com.poliwallet.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observa los movimientos activos, del más reciente al más antiguo (historial, CU-09). */
class GetTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(): Flow<List<TransactionDetail>> = transactionRepository.observeTransactionDetails()
}
