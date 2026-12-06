package com.poliwallet.domain.model

enum class PaymentMethodType { CASH, DEBIT_CARD, CREDIT_CARD, TRANSFER, OTHER }

/**
 * Método de pago configurado por el usuario. Los métodos precargados tienen [systemKey].
 */
data class PaymentMethod(
    val id: String,
    val userId: String?,
    val name: String,
    val systemKey: String?,
    val methodType: PaymentMethodType,
    val isActive: Boolean,
)
