package com.poliwallet.domain.calculation

import com.poliwallet.domain.model.Budget
import com.poliwallet.domain.model.BudgetPeriodType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class BudgetCalculatorTest {

    private val now = Instant.parse("2026-12-04T12:00:00Z")

    private fun sampleBudget(
        amountMinor: Long = 100_000L, // $1,000.00
        periodType: BudgetPeriodType = BudgetPeriodType.WEEKLY,
        startDate: LocalDate = LocalDate.of(2026, 12, 1),
        endDate: LocalDate? = null,
    ) = Budget(
        id = "budget-1",
        userId = null,
        categoryId = null,
        amountMinor = amountMinor,
        periodType = periodType,
        startDate = startDate,
        endDate = endDate,
        version = 1,
        createdAt = now,
        updatedAt = now,
        deletedAt = null,
    )

    @Test
    fun `periodo semanal inicia en lunes y termina en domingo`() {
        // 2026-12-04 es viernes → semana lunes 2026-11-30 a domingo 2026-12-06
        val friday = LocalDate.of(2026, 12, 4)
        val range = BudgetPeriodResolver.resolve(sampleBudget(periodType = BudgetPeriodType.WEEKLY), friday)
        assertEquals(LocalDate.of(2026, 11, 30), range.start)
        assertEquals(LocalDate.of(2026, 12, 6), range.endInclusive)

        // Si ya es lunes, empieza ese mismo día
        val monday = LocalDate.of(2026, 11, 30)
        assertEquals(range, BudgetPeriodResolver.weekOf(monday))

        // Si es domingo, pertenece a la semana que inició el lunes previo
        val sunday = LocalDate.of(2026, 12, 6)
        assertEquals(range, BudgetPeriodResolver.weekOf(sunday))
    }

    @Test
    fun `periodo mensual cubre del dia 1 al ultimo del mes`() {
        val budget = sampleBudget(periodType = BudgetPeriodType.MONTHLY)
        val range = BudgetPeriodResolver.resolve(budget, LocalDate.of(2026, 2, 14))
        assertEquals(LocalDate.of(2026, 2, 1), range.start)
        assertEquals(LocalDate.of(2026, 2, 28), range.endInclusive)
    }

    @Test
    fun `periodo personalizado usa startDate y endDate del presupuesto`() {
        val start = LocalDate.of(2026, 12, 1)
        val end = LocalDate.of(2026, 12, 15)
        val budget = sampleBudget(
            periodType = BudgetPeriodType.CUSTOM,
            startDate = start,
            endDate = end,
        )
        assertEquals(DateRange(start, end), BudgetPeriodResolver.resolve(budget, LocalDate.of(2026, 12, 4)))
    }

    @Test
    fun `calcula gastado, restante y porcentaje con aritmetica entera`() {
        val budget = sampleBudget(amountMinor = 100_000L) // $1,000.00
        val period = BudgetPeriodResolver.weekOf(LocalDate.of(2026, 12, 4))

        val half = BudgetCalculator.calculate(budget, spentMinor = 50_000L, period = period)
        assertEquals(50_000L, half.spentMinor)
        assertEquals(50_000L, half.remainingMinor)
        assertEquals(50, half.usedPercent)
        assertFalse(half.isExceeded)

        val exact = BudgetCalculator.calculate(budget, spentMinor = 100_000L, period = period)
        assertEquals(0L, exact.remainingMinor)
        assertEquals(100, exact.usedPercent)
        assertFalse(exact.isExceeded)

        val exceeded = BudgetCalculator.calculate(budget, spentMinor = 125_000L, period = period)
        assertEquals(-25_000L, exceeded.remainingMinor)
        assertEquals(125, exceeded.usedPercent)
        assertTrue(exceeded.isExceeded)
    }
}
