package com.poliwallet.core.util

import com.poliwallet.domain.model.TransactionType
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * Formatea importes almacenados como centavos enteros (`Long`) a cadena MXN para presentación.
 * Usa [BigDecimal] a partir de centavos; nunca convierte a `Double`/`Float` (DD-04).
 */
object MoneyFormatter {

    private val mxLocale: Locale = Locale.Builder().setLanguage("es").setRegion("MX").build()
    private val mxnCurrency: Currency = Currency.getInstance("MXN")

    fun formatMxn(amountMinor: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(mxLocale).apply {
            currency = mxnCurrency
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        val decimal = BigDecimal.valueOf(amountMinor, 2)
        return formatter.format(decimal)
    }

    fun formatSignedMxn(amountMinor: Long, type: TransactionType): String {
        val base = formatMxn(amountMinor)
        return when (type) {
            TransactionType.INCOME -> "+$base"
            TransactionType.EXPENSE -> "-$base"
        }
    }
}
