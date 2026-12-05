package com.poliwallet.domain.validation

/** Errores de validación de un movimiento (CP-01, CP-02). La UI los traduce a `strings.xml`. */
sealed interface TransactionValidationError {
    /** Importe cero o negativo (CP-02). */
    data object AmountMustBePositive : TransactionValidationError

    /** Falta la categoría (CP-01). */
    data object CategoryRequired : TransactionValidationError

    /** La categoría indicada no existe o está inactiva. */
    data object CategoryNotFound : TransactionValidationError

    /** La categoría no corresponde al tipo de movimiento (por ejemplo, un gasto con categoría de ingreso). */
    data object CategoryTypeMismatch : TransactionValidationError

    /** Moneda distinta de MXN. */
    data class UnsupportedCurrency(val code: String) : TransactionValidationError
}
