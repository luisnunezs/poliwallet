package com.poliwallet.domain.calculation

/**
 * Resultado de evaluar los umbrales de un presupuesto (D-10, RN-08).
 *
 * @property notifyThreshold umbral más alto recién cruzado; es el único que se notifica.
 * @property consumedThresholds todos los umbrales recién cruzados (incluye [notifyThreshold]).
 *   Deben registrarse como ya notificados para no avisar después de umbrales menores.
 */
data class ThresholdCrossing(
    val notifyThreshold: Int,
    val consumedThresholds: Set<Int>,
)

/**
 * Evalúa qué umbral de un presupuesto se acaba de cruzar. Función pura y sin estado: solo decide
 * el cruce; si se notifica o no (permiso, horario de silencio, preferencias) lo decide otra capa.
 * Usa únicamente enteros (el porcentaje viene de `BudgetCalculator`).
 */
object BudgetThresholdEvaluator {

    const val MIN_THRESHOLD: Int = 1
    const val MAX_THRESHOLD: Int = 100

    /** Umbrales iniciales propuestos en el SDD; todos editables y opt-in. */
    val DEFAULT_THRESHOLDS: List<Int> = listOf(50, 75, 90, 100)

    /**
     * @param usedPercent porcentaje consumido (entero, redondeado hacia abajo; puede superar 100).
     * @param enabledThresholds umbrales activos según las preferencias del usuario.
     * @param alreadyNotified umbrales ya notificados en el periodo vigente del presupuesto.
     * @return el cruce a notificar, o `null` si no hay ningún umbral nuevo.
     */
    fun evaluate(
        usedPercent: Int,
        enabledThresholds: Collection<Int>,
        alreadyNotified: Set<Int>,
    ): ThresholdCrossing? {
        val crossed = enabledThresholds
            .filter { it in MIN_THRESHOLD..MAX_THRESHOLD }
            .filter { it <= usedPercent }
            .filter { it !in alreadyNotified }
            .toSet()
        val highest = crossed.maxOrNull() ?: return null
        return ThresholdCrossing(
            notifyThreshold = highest,
            consumedThresholds = crossed,
        )
    }
}