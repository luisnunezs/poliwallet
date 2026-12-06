package com.poliwallet.domain.usecase

import com.poliwallet.domain.common.IdGenerator
import com.poliwallet.domain.model.Currency
import com.poliwallet.domain.model.SyncStatus
import com.poliwallet.domain.model.Transaction
import com.poliwallet.domain.model.TransactionType
import com.poliwallet.domain.model.toCategoryType
import com.poliwallet.domain.notification.BudgetAlertEvaluator
import com.poliwallet.domain.repository.CategoryRepository
import com.poliwallet.domain.repository.TransactionRepository
import com.poliwallet.domain.validation.TransactionValidationError
import com.poliwallet.domain.validation.TransactionValidator
import kotlinx.coroutines.CancellationException
import java.time.Clock
import javax.inject.Inject

/**
 * Registra un ingreso o gasto (D-07, CU-02, RN-01, RN-02).
 *
 * 1. Valida importe > 0, categoría obligatoria (que exista y corresponda al tipo) y moneda MXN.
 * 2. Si hay errores, no persiste nada y devuelve [CreateTransactionResult.Invalid].
 * 3. Si es válido, genera un UUID local y guarda el movimiento con estado PENDING. El repositorio
 *    escribe el movimiento y la operación outbox en una sola transacción.
 * 4. Si es un gasto, evalúa las alertas de presupuesto (D-10). Un fallo en las alertas nunca
 *    invalida un movimiento ya guardado.
 */
class CreateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val idGenerator: IdGenerator,
    private val clock: Clock,
    private val budgetAlertEvaluator: BudgetAlertEvaluator,
) {

    suspend operator fun invoke(command: CreateTransactionCommand): CreateTransactionResult {
        val errors = TransactionValidator.validate(command).toMutableList()

        val categoryId = command.categoryId?.trim()
        if (!categoryId.isNullOrEmpty()) {
            val category = categoryRepository.getById(categoryId)
            when {
                category == null || !category.isActive -> errors += TransactionValidationError.CategoryNotFound
                category.type != command.type.toCategoryType() ->
                    errors += TransactionValidationError.CategoryTypeMismatch
            }
        }

        if (errors.isNotEmpty()) return CreateTransactionResult.Invalid(errors)

        val now = clock.instant()
        val transaction = Transaction(
            id = idGenerator.newId(),
            userId = null, // Se asigna al vincular la cuenta (fase Auth).
            type = command.type,
            amountMinor = command.amountMinor,
            currency = requireNotNull(Currency.fromCode(command.currencyCode)),
            categoryId = requireNotNull(categoryId),
            paymentMethodId = command.paymentMethodId?.takeIf { it.isNotBlank() },
            universityPlaceId = null,
            occurredAt = command.occurredAt,
            description = command.description?.trim()?.takeIf { it.isNotEmpty() },
            version = 1,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            syncStatus = SyncStatus.PENDING,
        )
        transactionRepository.save(transaction)

        if (transaction.type == TransactionType.EXPENSE) {
            try {
                budgetAlertEvaluator.evaluate(transaction.categoryId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Las alertas son secundarias: el movimiento ya quedó guardado.
            }
        }
        return CreateTransactionResult.Success(transaction)
    }
}