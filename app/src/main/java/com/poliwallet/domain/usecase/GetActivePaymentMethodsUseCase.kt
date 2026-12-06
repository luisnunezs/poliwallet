package com.poliwallet.domain.usecase

import com.poliwallet.domain.model.PaymentMethod
import com.poliwallet.domain.repository.PaymentMethodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observa los métodos de pago activos disponibles para el usuario. */
class GetActivePaymentMethodsUseCase @Inject constructor(
    private val paymentMethodRepository: PaymentMethodRepository,
) {
    operator fun invoke(): Flow<List<PaymentMethod>> =
        paymentMethodRepository.observeActivePaymentMethods()
}
