package com.poliwallet.presentation.feature.movements

import androidx.annotation.StringRes
import com.poliwallet.domain.model.SyncStatus
import com.poliwallet.domain.model.TransactionType

data class MovementItemUi(
    val id: String,
    val type: TransactionType,
    val formattedAmount: String,
    @param:StringRes val categoryLabelRes: Int?,
    val categoryFallbackName: String,
    @param:StringRes val paymentMethodLabelRes: Int?,
    val paymentMethodFallbackName: String?,
    val formattedDate: String,
    val description: String?,
    val syncStatus: SyncStatus,
)

sealed interface MovementsUiState {
    data object Loading : MovementsUiState
    data object Empty : MovementsUiState
    data class Content(val items: List<MovementItemUi>) : MovementsUiState
}
