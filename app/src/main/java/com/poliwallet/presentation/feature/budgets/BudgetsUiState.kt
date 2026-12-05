package com.poliwallet.presentation.feature.budgets

import androidx.annotation.StringRes
import com.poliwallet.domain.model.BudgetPeriodType

data class BudgetItemUi(
    val id: String,
    val isGeneral: Boolean,
    @param:StringRes val categoryLabelRes: Int?,
    val categoryFallbackName: String,
    val periodType: BudgetPeriodType,
    val periodRange: String,
    val formattedLimit: String,
    val formattedSpent: String,
    /** Si [isExceeded], es el importe excedido; si no, lo que resta. */
    val formattedRemaining: String,
    val usedPercent: Int,
    /** 0f..1f solo para dibujar la barra; el porcentaje real (entero) viene de dominio. */
    val progress: Float,
    val isExceeded: Boolean,
)

data class BudgetCategoryOptionUi(
    val id: String,
    @param:StringRes val labelRes: Int?,
    val fallbackName: String,
)

data class BudgetFormState(
    @param:StringRes val amountErrorRes: Int? = null,
    @param:StringRes val generalErrorRes: Int? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
)

sealed interface BudgetsUiState {
    data object Loading : BudgetsUiState
    data object Empty : BudgetsUiState
    data class Content(val items: List<BudgetItemUi>) : BudgetsUiState
}