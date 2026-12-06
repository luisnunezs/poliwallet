package com.poliwallet.domain.calculation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BudgetThresholdEvaluatorTest {

    private val defaults = BudgetThresholdEvaluator.DEFAULT_THRESHOLDS

    private fun evaluate(
        usedPercent: Int,
        enabled: Collection<Int> = defaults,
        notified: Set<Int> = emptySet(),
    ) = BudgetThresholdEvaluator.evaluate(usedPercent, enabled, notified)

    @Test
    fun `por debajo del primer umbral no notifica`() {
        assertNull(evaluate(49))
    }

    @Test
    fun `exactamente en el umbral notifica`() {
        val result = evaluate(50)
        assertEquals(50, result?.notifyThreshold)
        assertEquals(setOf(50), result?.consumedThresholds)
    }

    @Test
    fun `un salto grande notifica solo el umbral mas alto y consume los menores`() {
        val result = evaluate(95)
        assertEquals(90, result?.notifyThreshold)
        assertEquals(setOf(50, 75, 90), result?.consumedThresholds)
    }

    @Test
    fun `un umbral ya notificado no se repite`() {
        assertNull(evaluate(60, notified = setOf(50)))
    }

    @Test
    fun `cruzar un umbral superior despues del primero notifica solo el nuevo`() {
        val result = evaluate(80, notified = setOf(50))
        assertEquals(75, result?.notifyThreshold)
        assertEquals(setOf(75), result?.consumedThresholds)
    }

    @Test
    fun `al llegar a 100 notifica y exceder mas no genera otro aviso`() {
        val first = evaluate(100, notified = setOf(50, 75, 90))
        assertEquals(100, first?.notifyThreshold)
        assertNull(evaluate(130, notified = setOf(50, 75, 90, 100)))
    }

    @Test
    fun `sin umbrales activos no notifica`() {
        assertNull(evaluate(95, enabled = emptyList()))
    }

    @Test
    fun `solo se evaluan los umbrales activos`() {
        assertNull(evaluate(95, enabled = listOf(100)))
        assertEquals(100, evaluate(100, enabled = listOf(100))?.notifyThreshold)
    }

    @Test
    fun `umbrales fuera de rango se ignoran`() {
        assertNull(evaluate(100, enabled = listOf(0, -5, 150)))
    }

    @Test
    fun `limite cero con gasto equivale a porcentaje maximo y notifica 100`() {
        val result = evaluate(Int.MAX_VALUE)
        assertEquals(100, result?.notifyThreshold)
        assertEquals(setOf(50, 75, 90, 100), result?.consumedThresholds)
    }
}