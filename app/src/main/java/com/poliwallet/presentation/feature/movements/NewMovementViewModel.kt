package com.poliwallet.presentation.feature.movements

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poliwallet.R
import com.poliwallet.domain.model.TransactionType
import com.poliwallet.domain.model.toCategoryType
import com.poliwallet.domain.usecase.CreateTransactionCommand
import com.poliwallet.domain.usecase.CreateTransactionResult
import com.poliwallet.domain.usecase.CreateTransactionUseCase
import com.poliwallet.domain.usecase.GetActiveCategoriesUseCase
import com.poliwallet.domain.usecase.GetActivePaymentMethodsUseCase
import com.poliwallet.domain.usecase.GetLastUsedPaymentMethodUseCase
import com.poliwallet.domain.usecase.SaveLastUsedPaymentMethodUseCase
import com.poliwallet.domain.validation.AmountParseResult
import com.poliwallet.domain.validation.AmountParser
import com.poliwallet.domain.validation.TransactionValidationError
import com.poliwallet.presentation.components.CatalogLabels
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/**
 * ViewModel de "Nuevo movimiento".
 *
 * Persiste los campos del formulario en [SavedStateHandle] para conservar valores ante rotaciones
 * o recreación del proceso (base para CP-04).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NewMovementViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val createTransaction: CreateTransactionUseCase,
    getActiveCategories: GetActiveCategoriesUseCase,
    getActivePaymentMethods: GetActivePaymentMethodsUseCase,
    private val getLastUsedPaymentMethod: GetLastUsedPaymentMethodUseCase,
    private val saveLastUsedPaymentMethod: SaveLastUsedPaymentMethodUseCase,
    private val clock: Clock,
) : ViewModel() {

    /** UUID del último movimiento guardado (para asociarle la foto del ticket). */
    var lastSavedTransactionId: String? = null
        private set

    private data class FormFields(
        val type: TransactionType,
        val amountText: String,
        val categoryId: String?,
        val paymentMethodId: String?,
        val date: LocalDate,
        val description: String,
    )

    private data class TransientState(
        @param:StringRes val amountErrorRes: Int? = null,
        @param:StringRes val categoryErrorRes: Int? = null,
        @param:StringRes val generalErrorRes: Int? = null,
        val isSaving: Boolean = false,
        val saved: Boolean = false,
    )

    private val defaultEpochDay: Long = LocalDate.now(clock).toEpochDay()

    private val typeFlow = savedStateHandle
        .getStateFlow(KEY_TYPE, TransactionType.EXPENSE.name)
        .map { raw -> runCatching { TransactionType.valueOf(raw) }.getOrDefault(TransactionType.EXPENSE) }

    private val amountTextFlow = savedStateHandle.getStateFlow(KEY_AMOUNT_TEXT, "")
    private val categoryIdFlow = savedStateHandle.getStateFlow<String?>(KEY_CATEGORY_ID, null)
    private val paymentMethodIdFlow = savedStateHandle.getStateFlow<String?>(KEY_PAYMENT_METHOD_ID, null)
    private val dateFlow = savedStateHandle
        .getStateFlow(KEY_DATE_EPOCH_DAY, defaultEpochDay)
        .map(LocalDate::ofEpochDay)
    private val descriptionFlow = savedStateHandle.getStateFlow(KEY_DESCRIPTION, "")

    private val transientState = MutableStateFlow(TransientState())

    private val categoriesFlow = typeFlow
        .flatMapLatest { type -> getActiveCategories(type.toCategoryType()) }
        .map { list ->
            list.map { category ->
                CatalogOptionUi(
                    id = category.id,
                    labelRes = CatalogLabels.categoryLabelRes(category.systemKey),
                    fallbackName = category.name,
                )
            }
        }

    private val paymentMethodsFlow = getActivePaymentMethods()
        .map { list ->
            list.map { method ->
                CatalogOptionUi(
                    id = method.id,
                    labelRes = CatalogLabels.paymentMethodLabelRes(method.systemKey),
                    fallbackName = method.name,
                )
            }
        }

    private val formFieldsFlow = combine(
        typeFlow,
        amountTextFlow,
        categoryIdFlow,
        paymentMethodIdFlow,
        dateFlow,
    ) { type, amountText, categoryId, paymentMethodId, date ->
        FormFields(
            type = type,
            amountText = amountText,
            categoryId = categoryId,
            paymentMethodId = paymentMethodId,
            date = date,
            description = "",
        )
    }.combine(descriptionFlow) { fields, description ->
        fields.copy(description = description)
    }

    val uiState: StateFlow<NewMovementUiState> = combine(
        formFieldsFlow,
        categoriesFlow,
        paymentMethodsFlow,
        transientState,
    ) { fields, categories, paymentMethods, transient ->
        val validCategoryId = fields.categoryId?.takeIf { id -> categories.any { it.id == id } }
        NewMovementUiState(
            type = fields.type,
            amountText = fields.amountText,
            selectedCategoryId = validCategoryId,
            selectedPaymentMethodId = fields.paymentMethodId,
            date = fields.date,
            description = fields.description,
            categories = categories,
            paymentMethods = paymentMethods,
            amountErrorRes = transient.amountErrorRes,
            categoryErrorRes = transient.categoryErrorRes,
            generalErrorRes = transient.generalErrorRes,
            isSaving = transient.isSaving,
            saved = transient.saved,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NewMovementUiState(date = LocalDate.ofEpochDay(defaultEpochDay)),
    )

    init {
        if (savedStateHandle.get<Boolean>(KEY_PAYMENT_METHOD_INITIALIZED) != true) {
            viewModelScope.launch {
                val lastUsed = getLastUsedPaymentMethod().first()
                if (savedStateHandle.get<Boolean>(KEY_PAYMENT_METHOD_INITIALIZED) != true) {
                    savedStateHandle[KEY_PAYMENT_METHOD_ID] = lastUsed
                    savedStateHandle[KEY_PAYMENT_METHOD_INITIALIZED] = true
                }
            }
        }
    }

    fun onTypeChange(type: TransactionType) {
        val current = runCatching {
            TransactionType.valueOf(savedStateHandle.get<String>(KEY_TYPE) ?: TransactionType.EXPENSE.name)
        }.getOrDefault(TransactionType.EXPENSE)
        if (current != type) {
            savedStateHandle[KEY_TYPE] = type.name
            // Al cambiar entre gasto e ingreso se limpia la categoría para evitar incompatibilidad.
            savedStateHandle[KEY_CATEGORY_ID] = null
            transientState.update { it.copy(categoryErrorRes = null, generalErrorRes = null) }
        }
    }

    fun onAmountChange(text: String) {
        savedStateHandle[KEY_AMOUNT_TEXT] = text
        transientState.update { it.copy(amountErrorRes = null, generalErrorRes = null) }
    }

    fun onCategorySelected(categoryId: String) {
        savedStateHandle[KEY_CATEGORY_ID] = categoryId
        transientState.update { it.copy(categoryErrorRes = null, generalErrorRes = null) }
    }

    fun onPaymentMethodSelected(paymentMethodId: String?) {
        savedStateHandle[KEY_PAYMENT_METHOD_ID] = paymentMethodId
        savedStateHandle[KEY_PAYMENT_METHOD_INITIALIZED] = true
    }

    fun onDateSelected(date: LocalDate) {
        savedStateHandle[KEY_DATE_EPOCH_DAY] = date.toEpochDay()
    }

    fun onDescriptionChange(text: String) {
        savedStateHandle[KEY_DESCRIPTION] = text
    }

    fun onSaveClick() {
        val state = uiState.value
        if (state.isSaving) return

        when (val parsed = AmountParser.parseToMinor(state.amountText)) {
            is AmountParseResult.Valid -> {
                val occurredAt = resolveOccurredAt(state.date)
                val command = CreateTransactionCommand(
                    type = state.type,
                    amountMinor = parsed.amountMinor,
                    categoryId = state.selectedCategoryId,
                    occurredAt = occurredAt,
                    paymentMethodId = state.selectedPaymentMethodId,
                    description = state.description,
                )
                submitCommand(command)
            }

            else -> {
                val categoryError = if (state.selectedCategoryId.isNullOrBlank()) {
                    R.string.error_category_required
                } else {
                    null
                }
                transientState.update {
                    it.copy(
                        amountErrorRes = parsed.toErrorStringRes(),
                        categoryErrorRes = categoryError,
                        generalErrorRes = null,
                    )
                }
            }
        }
    }

    fun onNavigationHandled() {
        transientState.update { it.copy(saved = false) }
    }

    private fun submitCommand(command: CreateTransactionCommand) {
        transientState.update {
            it.copy(
                isSaving = true,
                amountErrorRes = null,
                categoryErrorRes = null,
                generalErrorRes = null,
            )
        }
        viewModelScope.launch {
            try {
                when (val result = createTransaction(command)) {
                    is CreateTransactionResult.Success -> {
                        lastSavedTransactionId = result.transaction.id
                        saveLastUsedPaymentMethod(command.paymentMethodId)
                        transientState.update { it.copy(isSaving = false, saved = true) }
                    }

                    is CreateTransactionResult.Invalid -> {
                        val amountError = result.errors
                            .firstOrNull { it is TransactionValidationError.AmountMustBePositive }
                            ?.toStringRes()
                        val categoryError = result.errors
                            .firstOrNull {
                                it is TransactionValidationError.CategoryRequired ||
                                    it is TransactionValidationError.CategoryNotFound ||
                                    it is TransactionValidationError.CategoryTypeMismatch
                            }
                            ?.toStringRes()
                        val generalError = result.errors
                            .firstOrNull { it is TransactionValidationError.UnsupportedCurrency }
                            ?.toStringRes()
                        transientState.update {
                            it.copy(
                                isSaving = false,
                                amountErrorRes = amountError,
                                categoryErrorRes = categoryError,
                                generalErrorRes = generalError,
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                transientState.update {
                    it.copy(
                        isSaving = false,
                        generalErrorRes = R.string.error_save_unexpected,
                    )
                }
            }
        }
    }

    private fun resolveOccurredAt(selectedDate: LocalDate): Instant {
        val today = LocalDate.now(clock)
        return if (selectedDate == today) {
            clock.instant()
        } else {
            selectedDate.atTime(12, 0).atZone(clock.zone).toInstant()
        }
    }

    companion object {
        private const val KEY_TYPE = "new_movement_type"
        private const val KEY_AMOUNT_TEXT = "new_movement_amount_text"
        private const val KEY_CATEGORY_ID = "new_movement_category_id"
        private const val KEY_PAYMENT_METHOD_ID = "new_movement_payment_method_id"
        private const val KEY_PAYMENT_METHOD_INITIALIZED = "new_movement_pm_initialized"
        private const val KEY_DATE_EPOCH_DAY = "new_movement_date_epoch_day"
        private const val KEY_DESCRIPTION = "new_movement_description"
    }
}
