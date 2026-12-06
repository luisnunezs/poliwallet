package com.poliwallet.domain.repository

import kotlinx.coroutines.flow.Flow

/** Preferencias locales del usuario (DataStore). */
interface UserPreferencesRepository {

    /** Último método de pago usado; sirve para prellenar el formulario de "Nuevo movimiento". */
    val lastUsedPaymentMethodId: Flow<String?>

    suspend fun setLastUsedPaymentMethodId(id: String?)
}
