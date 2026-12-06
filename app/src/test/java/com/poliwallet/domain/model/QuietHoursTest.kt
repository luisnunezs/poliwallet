package com.poliwallet.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class QuietHoursTest {

    private fun at(hour: Int, minute: Int = 0) = LocalTime.of(hour, minute)

    private fun window(start: Int, end: Int, enabled: Boolean = true) =
        QuietHours(enabled = enabled, startMinuteOfDay = start, endMinuteOfDay = end)

    @Test
    fun `desactivado nunca es horario de silencio`() {
        val quiet = window(start = 22 * 60, end = 7 * 60, enabled = false)
        assertFalse(quiet.isQuiet(at(23)))
        assertFalse(quiet.isQuiet(at(3)))
    }

    @Test
    fun `ventana dentro del mismo dia incluye el inicio y excluye el fin`() {
        val quiet = window(start = 13 * 60, end = 15 * 60)
        assertFalse(quiet.isQuiet(at(12, 59)))
        assertTrue(quiet.isQuiet(at(13, 0)))
        assertTrue(quiet.isQuiet(at(14, 59)))
        assertFalse(quiet.isQuiet(at(15, 0)))
    }

    @Test
    fun `ventana que cruza la medianoche cubre noche y madrugada`() {
        val quiet = window(start = 22 * 60, end = 7 * 60)
        assertFalse(quiet.isQuiet(at(21, 59)))
        assertTrue(quiet.isQuiet(at(22, 0)))
        assertTrue(quiet.isQuiet(at(23, 30)))
        assertTrue(quiet.isQuiet(at(0, 0)))
        assertTrue(quiet.isQuiet(at(6, 59)))
        assertFalse(quiet.isQuiet(at(7, 0)))
        assertFalse(quiet.isQuiet(at(12, 0)))
    }

    @Test
    fun `inicio igual a fin no silencia nada`() {
        val quiet = window(start = 8 * 60, end = 8 * 60)
        assertFalse(quiet.isQuiet(at(8, 0)))
        assertFalse(quiet.isQuiet(at(20, 0)))
    }

    @Test
    fun `minutos fuera de rango se rechazan`() {
        assertThrows(IllegalArgumentException::class.java) { window(start = 24 * 60, end = 0) }
        assertThrows(IllegalArgumentException::class.java) { window(start = 0, end = -1) }
    }

    @Test
    fun `las preferencias por defecto son opt-in con los umbrales del SDD`() {
        val defaults = NotificationPreferences()
        assertFalse(defaults.budgetAlertsEnabled)
        assertTrue(defaults.enabledThresholds == setOf(50, 75, 90, 100))
        assertFalse(defaults.quietHours.enabled)
    }
}