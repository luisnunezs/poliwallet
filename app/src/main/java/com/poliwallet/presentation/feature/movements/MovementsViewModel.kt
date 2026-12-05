package com.poliwallet.presentation.feature.movements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poliwallet.core.util.DateFormatter
import com.poliwallet.core.util.MoneyFormatter
import com.poliwallet.domain.model.TransactionDetail
import com.poliwallet.domain.usecase.GetTransactionsUseCase
import com.poliwallet.presentation.components.CatalogLabels
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import javax.inject.Inject

@HiltViewModel
class MovementsViewModel @Inject constructor(
    getTransactions: GetTransactionsUseCase,
    private val clock: Clock,
) : ViewModel() {

    val uiState: StateFlow<MovementsUiState> = getTransactions()
        .map { details ->
            if (details.isEmpty()) {
                MovementsUiState.Empty
            } else {
                MovementsUiState.Content(details.map { it.toUi() })
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MovementsUiState.Loading,
        )

    private fun TransactionDetail.toUi(): MovementItemUi = MovementItemUi(
        id = transaction.id,
        type = transaction.type,
        formattedAmount = MoneyFormatter.formatSignedMxn(transaction.amountMinor, transaction.type),
        categoryLabelRes = CatalogLabels.categoryLabelRes(categorySystemKey),
        categoryFallbackName = categoryName,
        paymentMethodLabelRes = CatalogLabels.paymentMethodLabelRes(paymentMethodSystemKey),
        paymentMethodFallbackName = paymentMethodName,
        formattedDate = DateFormatter.formatInstantDate(transaction.occurredAt, clock.zone),
        description = transaction.description,
        syncStatus = transaction.syncStatus,
    )
}
