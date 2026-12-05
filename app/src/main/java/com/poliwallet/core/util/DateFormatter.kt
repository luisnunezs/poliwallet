package com.poliwallet.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {

    private val mxLocale: Locale = Locale.Builder().setLanguage("es").setRegion("MX").build()
    private val shortDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy", mxLocale)

    fun formatDate(date: LocalDate): String = date.format(shortDateFormatter)

    fun formatInstantDate(
        instant: Instant,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String = instant.atZone(zoneId).toLocalDate().format(shortDateFormatter)
}
