package com.poliwallet.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * CONTRATO FUTURO (fase Auth, Supabase Auth). En la fase 0/1 no tiene implementación ni binding en Hilt.
 *
 * Reglas del SDD:
 * - El cliente normaliza espacios y compara el dominio **exactamente** con `alumno.ipn.mx` (sin
 *   subdominios, dominios parecidos ni sufijos). El backend es la autoridad final.
 * - El acceso completo requiere el correo confirmado.
 * - El rol `directory_admin` nunca se asigna desde el cliente.
 */
interface AuthRepository {

    val currentSession: Flow<AuthSession?>

    suspend fun signUp(email: String, password: String): AuthResult

    suspend fun signIn(email: String, password: String): AuthResult

    suspend fun signOut()
}

data class AuthSession(
    val userId: String,
    val email: String,
    val emailConfirmed: Boolean,
    val role: UserRole,
)

enum class UserRole { STUDENT, DIRECTORY_ADMIN }

sealed interface AuthResult {
    data class Success(val session: AuthSession) : AuthResult
    data object EmailConfirmationRequired : AuthResult
    data object InvalidInstitutionalDomain : AuthResult
    data object InvalidCredentials : AuthResult
    data class Failure(val reason: String) : AuthResult
}
