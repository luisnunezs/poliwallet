package com.poliwallet.domain.calculation

import com.poliwallet.domain.model.Budget
import com.poliwallet.domain.model.BudgetPeriodType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * Calcula el periodo vigente de un presupuesto para una fecha de referencia.
 *
 * - WEEKLY: de lunes a domingo de la semana que contiene [today] (ISO-8601, decisión del equipo).
 * - MONTHLY: del primer al último día del mes de [today].
 * - CUSTOM: de `startDate` a `endDate` del presupuesto.
 */
object BudgetPeriodResolver {

    val WEEK_START: DayOfWeek = DayOfWeek.MONDAY

    fun resolve(budget: Budget, today: LocalDate): DateRange = when (budget.periodType) {
        BudgetPeriodType.WEEKLY -> weekOf(today)
        BudgetPeriodType.MONTHLY -> monthOf(today)
        BudgetPeriodType.CUSTOM -> DateRange(
            start = budget.startDate,
            endInclusive = requireNotNull(budget.endDate) { "Un presupuesto CUSTOM requiere endDate" },
        )
    }

    fun weekOf(date: LocalDate): DateRange {
        val start = date.with(TemporalAdjusters.previousOrSame(WEEK_START))
        return DateRange(start, start.plusDays(6))
    }

    fun monthOf(date: LocalDate): DateRange =
        DateRange(
            start = date.with(TemporalAdjusters.firstDayOfMonth()),
            endInclusive = date.with(TemporalAdjusters.lastDayOfMonth()),
        )
}
