package com.poliwallet.domain.repository

import com.poliwallet.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

/** Preferencias locales del usuario (DataStore). */
interface UserPreferencesRepository {

    /** Último método de pago usado; sirve para prellenar el formulario de "Nuevo movimiento". */
    val lastUsedPaymentMethodId: Flow<String?>

    suspend fun setLastUsedPaymentMethodId(id: String?)

    /** Rol actual del usuario (estudiante por defecto). */
    val userRole: Flow<UserRole>

    suspend fun setUserRole(role: UserRole)
}
