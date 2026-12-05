package com.poliwallet.domain.model

import com.poliwallet.domain.calculation.DateRange

/**
 * Resultado del cálculo de un presupuesto para un periodo concreto. Todo se calcula con aritmética
 * entera.
 *
 * @property usedPercent porcentaje consumido redondeado hacia abajo; puede superar 100.
 */
data class BudgetStatus(
    val budget: Budget,
    val period: DateRange,
    val spentMinor: Long,
    val remainingMinor: Long,
    val usedPercent: Int,
    val isExceeded: Boolean,
)
