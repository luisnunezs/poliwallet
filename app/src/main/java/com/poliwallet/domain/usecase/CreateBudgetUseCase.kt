package com.poliwallet.domain.usecase

import com.poliwallet.domain.calculation.BudgetPeriodResolver
import com.poliwallet.domain.common.IdGenerator
import com.poliwallet.domain.model.Budget
import com.poliwallet.domain.model.BudgetPeriodType
import com.poliwallet.domain.model.CategoryType
import com.poliwallet.domain.repository.BudgetRepository
import com.poliwallet.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Datos del formulario "Nuevo presupuesto". [amountMinor] ya viene en centavos. */
data class CreateBudgetCommand(
    val categoryId: String?,
    val amountMinor: Long,
    val periodType: BudgetPeriodType,
)

sealed interface BudgetValidationError {
    data object AmountMustBePositive : BudgetValidationError
    data object CategoryNotFound : BudgetValidationError
    data object CategoryMustBeExpense : BudgetValidationError
    data object UnsupportedPeriod : BudgetValidationError
    data object AlreadyExists : BudgetValidationError
}

sealed interface CreateBudgetResult {
    data class Success(val budget: Budget) : CreateBudgetResult
    data class Invalid(val errors: List<BudgetValidationError>) : CreateBudgetResult
}

/**
 * Crea un presupuesto semanal o mensual, general (categoría nula) o por categoría de gasto.
 * Valida importe > 0, categoría existente de tipo gasto y que no haya otro presupuesto activo
 * con la misma categoría y periodo. El repositorio guarda presupuesto + outbox en una transacción.
 */
class CreateBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val idGenerator: IdGenerator,
    private val clock: Clock,
) {

    suspend operator fun invoke(command: CreateBudgetCommand): CreateBudgetResult {
        val errors = mutableListOf<BudgetValidationError>()

        if (command.amountMinor <= 0L) errors += BudgetValidationError.AmountMustBePositive
        if (command.periodType == BudgetPeriodType.CUSTOM) errors += BudgetValidationError.UnsupportedPeriod

        val categoryId = command.categoryId?.trim()?.takeIf { it.isNotEmpty() }
        if (categoryId != null) {
            val category = categoryRepository.getById(categoryId)
            when {
                category == null || !category.isActive -> errors += BudgetValidationError.CategoryNotFound
                category.type != CategoryType.EXPENSE -> errors += BudgetValidationError.CategoryMustBeExpense
            }
        }

        if (errors.isEmpty()) {
            val duplicated = budgetRepository.observeBudgets().first().any {
                it.categoryId == categoryId && it.periodType == command.periodType
            }
            if (duplicated) errors += BudgetValidationError.AlreadyExists
        }

        if (errors.isNotEmpty()) return CreateBudgetResult.Invalid(errors)

        val now = clock.instant()
        val today = LocalDate.now(clock)
        val startDate = when (command.periodType) {
            BudgetPeriodType.WEEKLY -> BudgetPeriodResolver.weekOf(today).start
            BudgetPeriodType.MONTHLY, BudgetPeriodType.CUSTOM -> BudgetPeriodResolver.monthOf(today).start
        }
        val budget = Budget(
            id = idGenerator.newId(),
            userId = null, // Se asigna al vincular la cuenta (fase Auth).
            categoryId = categoryId,
            amountMinor = command.amountMinor,
            periodType = command.periodType,
            startDate = startDate,
            endDate = null,
            version = 1,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
        )
        budgetRepository.save(budget)
        return CreateBudgetResult.Success(budget)
    }
}