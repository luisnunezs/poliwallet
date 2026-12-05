package com.poliwallet.domain.calculation

import java.time.LocalDate

/** Rango de fechas cerrado `[start, endInclusive]` en la zona horaria del dispositivo. */
data class DateRange(val start: LocalDate, val endInclusive: LocalDate) {
    init {
        require(!endInclusive.isBefore(start)) { "endInclusive ($endInclusive) < start ($start)" }
    }

    operator fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(endInclusive)
}
