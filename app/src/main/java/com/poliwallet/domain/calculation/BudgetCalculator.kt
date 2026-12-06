package com.poliwallet.domain.calculation

import com.poliwallet.domain.model.Budget
import com.poliwallet.domain.model.BudgetStatus

/**
 * Cálculo puro del estado de un presupuesto. Solo usa aritmética `Long` (DD-04).
 */
object BudgetCalculator {

    fun calculate(budget: Budget, spentMinor: Long, period: DateRange): BudgetStatus {
        require(spentMinor >= 0) { "spentMinor no puede ser negativo" }
        val limit = budget.amountMinor
        val remaining = limit - spentMinor
        val usedPercent: Int = when {
            limit <= 0L -> if (spentMinor > 0L) Int.MAX_VALUE else 0
            else -> {
                val percent = Math.multiplyExact(spentMinor, 100L) / limit
                percent.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            }
        }
        return BudgetStatus(
            budget = budget,
            period = period,
            spentMinor = spentMinor,
            remainingMinor = remaining,
            usedPercent = usedPercent,
            isExceeded = spentMinor > limit,
        )
    }
}
