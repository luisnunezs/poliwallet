package com.poliwallet.domain.model

/**
 * Movimiento enriquecido con los datos que necesita la lista (nombre de categoría y método de pago).
 */
data class TransactionDetail(
    val transaction: Transaction,
    val categoryName: String,
    val categorySystemKey: String?,
    val categoryIcon: String,
    val paymentMethodName: String?,
    val paymentMethodSystemKey: String?,
)
