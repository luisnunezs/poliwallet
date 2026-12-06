package com.poliwallet.domain.validation

import com.poliwallet.domain.model.Currency
import com.poliwallet.domain.usecase.CreateTransactionCommand

/**
 * Validaciones sin estado de un comando de movimiento: importe > 0, categoría obligatoria y moneda MXN.
 * Devuelve todos los errores encontrados, no solo el primero.
 */
object TransactionValidator {

    fun validate(command: CreateTransactionCommand): List<TransactionValidationError> = buildList {
        if (command.amountMinor <= 0L) add(TransactionValidationError.AmountMustBePositive)
        if (command.categoryId.isNullOrBlank()) add(TransactionValidationError.CategoryRequired)
        if (Currency.fromCode(command.currencyCode) == null) {
            add(TransactionValidationError.UnsupportedCurrency(command.currencyCode))
        }
    }
}
