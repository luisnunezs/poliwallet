package com.poliwallet.presentation.feature.budgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poliwallet.R
import com.poliwallet.core.util.DateFormatter
import com.poliwallet.core.util.MoneyFormatter
import com.poliwallet.domain.model.BudgetPeriodType
import com.poliwallet.domain.model.BudgetStatus
import com.poliwallet.domain.model.Category
import com.poliwallet.domain.model.CategoryType
import com.poliwallet.domain.usecase.BudgetValidationError
import com.poliwallet.domain.usecase.CreateBudgetCommand
import com.poliwallet.domain.usecase.CreateBudgetResult
import com.poliwallet.domain.usecase.CreateBudgetUseCase
import com.poliwallet.domain.usecase.DeleteBudgetUseCase
import com.poliwallet.domain.usecase.GetActiveCategoriesUseCase
import com.poliwallet.domain.usecase.GetBudgetStatusesUseCase
import com.poliwallet.domain.validation.AmountParseResult
import com.poliwallet.domain.validation.AmountParser
import com.poliwallet.presentation.components.CatalogLabels
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BudgetsViewModel @Inject constructor(
    getBudgetStatuses: GetBudgetStatusesUseCase,
    getActiveCategories: GetActiveCategoriesUseCase,
    private val createBudget: CreateBudgetUseCase,
    private val deleteBudget: DeleteBudgetUseCase,
) : ViewModel() {

    private val expenseCategories = getActiveCategories(CategoryType.EXPENSE)

    val uiState: StateFlow<BudgetsUiState> = combine(
        getBudgetStatuses(),
        expenseCategories,
    ) { statuses, categories ->
        val categoriesById = categories.associateBy { it.id }
        if (statuses.isEmpty()) {
            BudgetsUiState.Empty
        } else {
            BudgetsUiState.Content(statuses.map { it.toUi(categoriesById) })
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetsUiState.Loading,
    )

    val categoryOptions: StateFlow<List<BudgetCategoryOptionUi>> = expenseCategories
        .map { list ->
            list.map { category ->
                BudgetCategoryOptionUi(
                    id = category.id,
                    labelRes = CatalogLabels.categoryLabelRes(category.systemKey),
                    fallbackName = category.name,
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val _formState = MutableStateFlow(BudgetFormState())
    val formState: StateFlow<BudgetFormState> = _formState

    fun onCreateClick(amountText: String, categoryId: String?, periodType: BudgetPeriodType) {
        if (_formState.value.isSaving) return

        when (val parsed = AmountParser.parseToMinor(amountText)) {
            is AmountParseResult.Valid -> submit(
                CreateBudgetCommand(
                    categoryId = categoryId,
                    amountMinor = parsed.amountMinor,
                    periodType = periodType,
                ),
            )

            else -> _formState.update {
                it.copy(amountErrorRes = parsed.toErrorRes(), generalErrorRes = null)
            }
        }
    }

    /** Limpia errores y el indicador de "guardado" (al cerrar el diálogo o tras guardar). */
    fun onFormHandled() {
        _formState.value = BudgetFormState()
    }

    fun onDeleteConfirmed(budgetId: String) {
        viewModelScope.launch {
            try {
                deleteBudget(budgetId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Room mantiene el dato intacto si la transacción falla; la lista no cambia.
            }
        }
    }

    private fun submit(command: CreateBudgetCommand) {
        _formState.update { BudgetFormState(isSaving = true) }
        viewModelScope.launch {
            try {
                when (val result = createBudget(command)) {
                    is CreateBudgetResult.Success ->
                        _formState.value = BudgetFormState(saved = true)

                    is CreateBudgetResult.Invalid -> {
                        val amountError = result.errors
                            .firstOrNull { it is BudgetValidationError.AmountMustBePositive }
                            ?.toStringRes()
                        val generalError = result.errors
                            .firstOrNull { it !is BudgetValidationError.AmountMustBePositive }
                            ?.toStringRes()
                        _formState.value = BudgetFormState(
                            amountErrorRes = amountError,
                            generalErrorRes = generalError,
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _formState.value = BudgetFormState(generalErrorRes = R.string.budgets_error_save_unexpected)
            }
        }
    }

    private fun BudgetStatus.toUi(categoriesById: Map<String, Category>): BudgetItemUi {
        val category = budget.categoryId?.let { categoriesById[it] }
        val shownRemaining = if (isExceeded) -remainingMinor else remainingMinor
        return BudgetItemUi(
            id = budget.id,
            isGeneral = budget.categoryId == null,
            categoryLabelRes = CatalogLabels.categoryLabelRes(category?.systemKey),
            categoryFallbackName = category?.name.orEmpty(),
            periodType = budget.periodType,
            periodRange = "${DateFormatter.formatDate(period.start)} – ${DateFormatter.formatDate(period.endInclusive)}",
            formattedLimit = MoneyFormatter.formatMxn(budget.amountMinor),
            formattedSpent = MoneyFormatter.formatMxn(spentMinor),
            formattedRemaining = MoneyFormatter.formatMxn(shownRemaining),
            usedPercent = usedPercent,
            progress = usedPercent.coerceIn(0, 100) / 100f,
            isExceeded = isExceeded,
        )
    }

    private fun AmountParseResult.toErrorRes(): Int = when (this) {
        is AmountParseResult.Valid -> R.string.error_amount_must_be_positive
        AmountParseResult.Empty -> R.string.error_amount_required
        AmountParseResult.InvalidFormat -> R.string.error_amount_invalid_format
        AmountParseResult.TooLarge -> R.string.error_amount_too_large
    }

    private fun BudgetValidationError.toStringRes(): Int = when (this) {
        BudgetValidationError.AmountMustBePositive -> R.string.error_amount_must_be_positive
        BudgetValidationError.CategoryNotFound -> R.string.error_category_not_found
        BudgetValidationError.CategoryMustBeExpense -> R.string.error_category_type_mismatch
        BudgetValidationError.UnsupportedPeriod -> R.string.budgets_error_unsupported_period
        BudgetValidationError.AlreadyExists -> R.string.budgets_error_already_exists
    }
}