package com.poliwallet.presentation.feature.movements

import androidx.annotation.StringRes
import com.poliwallet.domain.model.TransactionType
import java.time.LocalDate

data class CatalogOptionUi(
    val id: String,
    @param:StringRes val labelRes: Int?,
    val fallbackName: String,
)

data class NewMovementUiState(
    val type: TransactionType = TransactionType.EXPENSE,
    val amountText: String = "",
    val selectedCategoryId: String? = null,
    val selectedPaymentMethodId: String? = null,
    val date: LocalDate = LocalDate.now(),
    val description: String = "",
    val categories: List<CatalogOptionUi> = emptyList(),
    val paymentMethods: List<CatalogOptionUi> = emptyList(),
    @param:StringRes val amountErrorRes: Int? = null,
    @param:StringRes val categoryErrorRes: Int? = null,
    @param:StringRes val generalErrorRes: Int? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
) {
    val selectedCategory: CatalogOptionUi?
        get() = categories.firstOrNull { it.id == selectedCategoryId }

    val selectedPaymentMethod: CatalogOptionUi?
        get() = paymentMethods.firstOrNull { it.id == selectedPaymentMethodId }
}
