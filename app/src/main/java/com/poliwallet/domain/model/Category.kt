package com.poliwallet.domain.model

/**
 * Categoría de movimientos.
 *
 * @property ownerId `null` para categorías comunes precargadas; id de usuario para categorías propias.
 * @property systemKey clave estable de las categorías precargadas (por ejemplo `food`). La UI la usa
 *   para mostrar el nombre traducido desde `strings.xml`; las categorías propias tienen `null`.
 */
data class Category(
    val id: String,
    val ownerId: String?,
    val name: String,
    val systemKey: String?,
    val type: CategoryType,
    val icon: String,
    val isActive: Boolean,
)
