package com.poliwallet.domain.usecase

import com.poliwallet.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Obtiene el último método de pago utilizado (DataStore) para prellenar el formulario. */
class GetLastUsedPaymentMethodUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    operator fun invoke(): Flow<String?> = userPreferencesRepository.lastUsedPaymentMethodId
}
