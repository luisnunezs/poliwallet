package com.poliwallet.domain.validation

import java.math.BigDecimal

/** Resultado de convertir el texto capturado por el usuario a centavos. */
sealed interface AmountParseResult {
    data class Valid(val amountMinor: Long) : AmountParseResult
    data object Empty : AmountParseResult
    data object InvalidFormat : AmountParseResult
    data object TooLarge : AmountParseResult
}

/**
 * Convierte texto como `"125"`, `"125.5"` o `"125.50"` a centavos (`Long`).
 *
 * Reglas: solo dígitos con un punto decimal opcional y como máximo 2 decimales. No acepta signo,
 * separadores de miles, comas ni notación científica. El resultado puede ser 0; validar que sea
 * mayor que cero le corresponde a [TransactionValidator] (CP-02).
 * `BigDecimal` solo se usa para parsear sin perder precisión; el valor resultante es un `Long`.
 */
object AmountParser {

    /** Límite de seguridad: 10 mil millones de pesos. */
    const val MAX_AMOUNT_MINOR: Long = 1_000_000_000_000L

    private val FORMAT = Regex("""^\d+(\.\d{0,2})?$""")

    fun parseToMinor(text: String): AmountParseResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return AmountParseResult.Empty
        if (!FORMAT.matches(trimmed)) return AmountParseResult.InvalidFormat
        return try {
            val minor = BigDecimal(trimmed).movePointRight(2).longValueExact()
            if (minor > MAX_AMOUNT_MINOR) AmountParseResult.TooLarge else AmountParseResult.Valid(minor)
        } catch (_: ArithmeticException) {
            AmountParseResult.TooLarge
        } catch (_: NumberFormatException) {
            AmountParseResult.InvalidFormat
        }
    }
}
