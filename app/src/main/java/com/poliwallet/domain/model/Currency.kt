package com.poliwallet.domain.model

/**
 * Monedas soportadas. En la versión 1 solo se admite MXN (SRS: "Moneda: MXN").
 */
enum class Currency(val code: String) {
    MXN("MXN");

    companion object {
        val DEFAULT = MXN

        /** Devuelve la moneda para [code] (sin distinguir mayúsculas) o `null` si no está soportada. */
        fun fromCode(code: String?): Currency? =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) }
    }
}
