package com.poliwallet.domain.model

/** Tipo de movimiento financiero. */
enum class TransactionType { INCOME, EXPENSE }

/** Tipo de categoría: las categorías de gasto solo se ofrecen para gastos y las de ingreso para ingresos. */
enum class CategoryType { INCOME, EXPENSE }

fun TransactionType.toCategoryType(): CategoryType = when (this) {
    TransactionType.INCOME -> CategoryType.INCOME
    TransactionType.EXPENSE -> CategoryType.EXPENSE
}
