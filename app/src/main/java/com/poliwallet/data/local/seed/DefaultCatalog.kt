package com.poliwallet.data.local.seed

import com.poliwallet.domain.model.CategoryType
import com.poliwallet.domain.model.PaymentMethodType

/**
 * Catálogo común precargado en la primera ejecución (Regla 8).
 *
 * Usa UUIDs fijos y `systemKey` para que coincidan con las categorías comunes del backend en la
 * fase cloud y para que la UI traduzca el nombre desde `strings.xml` (Regla 7).
 */
object DefaultCatalog {

    data class SeedCategory(
        val id: String,
        val systemKey: String,
        val defaultName: String,
        val type: CategoryType,
        val icon: String,
    )

    data class SeedPaymentMethod(
        val id: String,
        val systemKey: String,
        val defaultName: String,
        val methodType: PaymentMethodType,
    )

    const val KEY_FOOD = "food"
    const val KEY_TRANSPORT = "transport"
    const val KEY_SCHOOL = "school"
    const val KEY_ENTERTAINMENT = "entertainment"
    const val KEY_HEALTH = "health"
    const val KEY_OTHER = "other"
    const val KEY_INCOME = "income"

    const val KEY_CASH = "cash"
    const val KEY_DEBIT_CARD = "debit_card"
    const val KEY_CREDIT_CARD = "credit_card"
    const val KEY_TRANSFER = "transfer"

    val categories: List<SeedCategory> = listOf(
        SeedCategory(
            id = "00000000-0000-4000-8000-000000000001",
            systemKey = KEY_FOOD,
            defaultName = "Comida",
            type = CategoryType.EXPENSE,
            icon = "restaurant",
        ),
        SeedCategory(
            id = "00000000-0000-4000-8000-000000000002",
            systemKey = KEY_TRANSPORT,
            defaultName = "Transporte",
            type = CategoryType.EXPENSE,
            icon = "directions_bus",
        ),
        SeedCategory(
            id = "00000000-0000-4000-8000-000000000003",
            systemKey = KEY_SCHOOL,
            defaultName = "Escuela",
            type = CategoryType.EXPENSE,
            icon = "school",
        ),
        SeedCategory(
            id = "00000000-0000-4000-8000-000000000004",
            systemKey = KEY_ENTERTAINMENT,
            defaultName = "Entretenimiento",
            type = CategoryType.EXPENSE,
            icon = "movie",
        ),
        SeedCategory(
            id = "00000000-0000-4000-8000-000000000005",
            systemKey = KEY_HEALTH,
            defaultName = "Salud",
            type = CategoryType.EXPENSE,
            icon = "medical_services",
        ),
        SeedCategory(
            id = "00000000-0000-4000-8000-000000000006",
            systemKey = KEY_OTHER,
            defaultName = "Otros",
            type = CategoryType.EXPENSE,
            icon = "category",
        ),
        SeedCategory(
            id = "00000000-0000-4000-8000-000000000007",
            systemKey = KEY_INCOME,
            defaultName = "Ingresos",
            type = CategoryType.INCOME,
            icon = "payments",
        ),
    )

    val paymentMethods: List<SeedPaymentMethod> = listOf(
        SeedPaymentMethod(
            id = "00000000-0000-4000-8000-000000000101",
            systemKey = KEY_CASH,
            defaultName = "Efectivo",
            methodType = PaymentMethodType.CASH,
        ),
        SeedPaymentMethod(
            id = "00000000-0000-4000-8000-000000000102",
            systemKey = KEY_DEBIT_CARD,
            defaultName = "Tarjeta de débito",
            methodType = PaymentMethodType.DEBIT_CARD,
        ),
        SeedPaymentMethod(
            id = "00000000-0000-4000-8000-000000000103",
            systemKey = KEY_CREDIT_CARD,
            defaultName = "Tarjeta de crédito",
            methodType = PaymentMethodType.CREDIT_CARD,
        ),
        SeedPaymentMethod(
            id = "00000000-0000-4000-8000-000000000104",
            systemKey = KEY_TRANSFER,
            defaultName = "Transferencia",
            methodType = PaymentMethodType.TRANSFER,
        ),
    )
}
