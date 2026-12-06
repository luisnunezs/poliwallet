package com.poliwallet.domain.notification

/**
 * Punto de entrada para evaluar alertas de presupuesto tras registrar un gasto (D-10).
 * Es una interfaz mínima para que los casos de uso que la disparan se prueben sin dependencias.
 */
fun interface BudgetAlertEvaluator {

    /**
     * @param categoryId categoría del gasto recién guardado: se evalúan el presupuesto general y
     *   el de esa categoría. Con `null` se evalúan todos los presupuestos.
     */
    suspend fun evaluate(categoryId: String?)
}