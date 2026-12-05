package com.poliwallet.domain.usecase

import com.poliwallet.domain.model.Transaction
import com.poliwallet.domain.validation.TransactionValidationError

sealed interface CreateTransactionResult {
    data class Success(val transaction: Transaction) : CreateTransactionResult
    data class Invalid(val errors: List<TransactionValidationError>) : CreateTransactionResult
}
