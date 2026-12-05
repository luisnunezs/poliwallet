package com.poliwallet.domain.usecase

import com.poliwallet.domain.repository.UserPreferencesRepository
import javax.inject.Inject

/** Guarda el último método de pago utilizado por el usuario en preferencias locales. */
class SaveLastUsedPaymentMethodUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(paymentMethodId: String?) {
        userPreferencesRepository.setLastUsedPaymentMethodId(paymentMethodId)
    }
}
