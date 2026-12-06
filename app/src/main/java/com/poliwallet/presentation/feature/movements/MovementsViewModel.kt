package com.poliwallet.presentation.feature.movements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poliwallet.domain.usecase.DeleteTransactionUseCase
import com.poliwallet.domain.usecase.GetTransactionsUseCase
import com.poliwallet.domain.usecase.ObservePendingSyncCountUseCase
import com.poliwallet.domain.usecase.SyncNowUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import javax.inject.Inject

/** Mensaje que la pantalla muestra en un Snackbar después de una acción. */
sealed interface MovementsMessage {
    data class SyncResult(val synced: Int, val failed: Int, val error: String?) : MovementsMessage
    data class SyncError(val error: String) : MovementsMessage
    data object Deleted : MovementsMessage
}

@HiltViewModel
class MovementsViewModel @Inject constructor(
    getTransactions: GetTransactionsUseCase,
    observePendingSyncCount: ObservePendingSyncCountUseCase,
    private val syncNow: SyncNowUseCase,
    private val deleteTransaction: DeleteTransactionUseCase,
    private val clock: Clock,
) : ViewModel() {

    val uiState: StateFlow<MovementsUiState> = getTransactions()
        .map { details ->
            if (details.isEmpty()) {
                MovementsUiState.Empty
            } else {
                MovementsUiState.Content(details.map { it.toMovementItemUi(clock) })
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MovementsUiState.Loading,
        )

    val pendingCount: StateFlow<Int> = observePendingSyncCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0,
        )

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _message = MutableStateFlow<MovementsMessage?>(null)
    val message: StateFlow<MovementsMessage?> = _message.asStateFlow()

    fun onSyncClick() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val report = syncNow()
                _message.value = MovementsMessage.SyncResult(report.synced, report.failed, report.lastError)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = MovementsMessage.SyncError(e.message ?: e.javaClass.simpleName)
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun onDeleteConfirmed(transactionId: String) {
        viewModelScope.launch {
            if (deleteTransaction(transactionId)) {
                _message.value = MovementsMessage.Deleted
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
