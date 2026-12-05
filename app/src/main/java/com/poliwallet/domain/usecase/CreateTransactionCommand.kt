package com.poliwallet.domain.usecase

import com.poliwallet.domain.model.Currency
import com.poliwallet.domain.model.TransactionType
import java.time.Instant

/**
 * Datos capturados en el formulario "Nuevo movimiento". [amountMinor] ya viene en centavos
 * (la UI lo convierte con `AmountParser`).
 */
data class CreateTransactionCommand(
    val type: TransactionType,
    val amountMinor: Long,
    val categoryId: String?,
    val occurredAt: Instant,
    val currencyCode: String = Currency.DEFAULT.code,
    val paymentMethodId: String? = null,
    val description: String? = null,
)
