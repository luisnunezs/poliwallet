package com.poliwallet.domain.model

import com.poliwallet.domain.calculation.BudgetThresholdEvaluator
import java.time.LocalTime

/**
 * Horario de silencio (D-10, RNF-14): dentro de la ventana no se muestran alertas.
 * Se guarda en minutos desde medianoche. Soporta ventanas que cruzan la medianoche
 * (por ejemplo, 22:00 a 07:00). Si inicio y fin son iguales no hay ventana de silencio,
 * para no silenciar las 24 horas por accidente.
 */
data class QuietHours(
    val enabled: Boolean,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
) {
    init {
        require(startMinuteOfDay in 0 until MINUTES_PER_DAY) { "startMinuteOfDay fuera de rango" }
        require(endMinuteOfDay in 0 until MINUTES_PER_DAY) { "endMinuteOfDay fuera de rango" }
    }

    /** `true` si [time] (hora local del dispositivo) cae dentro del horario de silencio. */
    fun isQuiet(time: LocalTime): Boolean {
        if (!enabled || startMinuteOfDay == endMinuteOfDay) return false
        val minute = time.hour * 60 + time.minute
        return if (startMinuteOfDay < endMinuteOfDay) {
            minute in startMinuteOfDay until endMinuteOfDay
        } else {
            minute >= startMinuteOfDay || minute < endMinuteOfDay
        }
    }

    companion object {
        const val MINUTES_PER_DAY: Int = 24 * 60

        /** Apagado por defecto; si el usuario lo activa, propone de 22:00 a 07:00. */
        val DEFAULT = QuietHours(enabled = false, startMinuteOfDay = 22 * 60, endMinuteOfDay = 7 * 60)
    }
}

/**
 * Preferencias de alertas de presupuesto. Opt-in: las alertas empiezan desactivadas y los
 * umbrales iniciales (50/75/90/100) son editables.
 */
data class NotificationPreferences(
    val budgetAlertsEnabled: Boolean = false,
    val enabledThresholds: Set<Int> = BudgetThresholdEvaluator.DEFAULT_THRESHOLDS.toSet(),
    val quietHours: QuietHours = QuietHours.DEFAULT,
)