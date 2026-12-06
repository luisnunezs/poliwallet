package com.poliwallet.domain.model

/**
 * Datos de una alerta de presupuesto lista para mostrarse (D-10). Los importes van en centavos.
 *
 * @property thresholdPercent umbral que se cruzó (50, 75, 90, 100...).
 * @property usedPercent porcentaje real consumido; puede superar el umbral o el 100.
 * @property categorySystemKey clave de catálogo si el presupuesto es de una categoría precargada.
 * @property categoryName nombre de respaldo para categorías propias del usuario.
 */
data class BudgetAlert(
    val budgetId: String,
    val isGeneral: Boolean,
    val categorySystemKey: String?,
    val categoryName: String?,
    val thresholdPercent: Int,
    val usedPercent: Int,
    val spentMinor: Long,
    val limitMinor: Long,
)