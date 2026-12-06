package com.poliwallet.domain.usecase

import com.poliwallet.domain.calculation.DateRange
import com.poliwallet.domain.common.IdGenerator
import com.poliwallet.domain.model.Category
import com.poliwallet.domain.model.CategoryType
import com.poliwallet.domain.model.Currency
import com.poliwallet.domain.model.SyncStatus
import com.poliwallet.domain.model.Transaction
import com.poliwallet.domain.notification.BudgetAlertEvaluator
import com.poliwallet.domain.model.TransactionDetail
import com.poliwallet.domain.model.TransactionType
import com.poliwallet.domain.repository.CategoryRepository
import com.poliwallet.domain.repository.TransactionRepository
import com.poliwallet.domain.validation.TransactionValidationError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

/**
 * Pruebas unitarias de [CreateTransactionUseCase].
 * Cubre CP-01 (gasto sin categoría o categoría inválida) y CP-02 (importe cero o negativo).
 */
class CreateTransactionUseCaseTest {

    private lateinit var transactionRepository: FakeTransactionRepository
    private lateinit var categoryRepository: FakeCategoryRepository
    private lateinit var useCase: CreateTransactionUseCase

    private val fixedInstant = Instant.parse("2026-12-04T18:30:00Z")
    private val fixedClock = Clock.fixed(fixedInstant, ZoneOffset.UTC)
    private val generatedUuid = "11111111-2222-4333-8444-555555555555"

    private val foodCategory = Category(
        id = "cat-food",
        ownerId = null,
        name = "Comida",
        systemKey = "food",
        type = CategoryType.EXPENSE,
        icon = "restaurant",
        isActive = true,
    )

    private val incomeCategory = Category(
        id = "cat-income",
        ownerId = null,
        name = "Ingresos",
        systemKey = "income",
        type = CategoryType.INCOME,
        icon = "payments",
        isActive = true,
    )

    private val inactiveCategory = Category(
        id = "cat-inactive",
        ownerId = null,
        name = "Inactiva",
        systemKey = null,
        type = CategoryType.EXPENSE,
        icon = "more",
        isActive = false,
    )

    @Before
    fun setUp() {
        transactionRepository = FakeTransactionRepository()
        categoryRepository = FakeCategoryRepository(
            listOf(foodCategory, incomeCategory, inactiveCategory),
        )
        useCase = CreateTransactionUseCase(
            transactionRepository = transactionRepository,
            categoryRepository = categoryRepository,
            idGenerator = IdGenerator { generatedUuid },
            clock = fixedClock,
            budgetAlertEvaluator = BudgetAlertEvaluator { },
        )
    }

    @Test
    fun `CP-02 importe cero rechaza movimiento y no inserta registro`() = runTest {
        val result = useCase(
            CreateTransactionCommand(
                type = TransactionType.EXPENSE,
                amountMinor = 0L,
                categoryId = foodCategory.id,
                occurredAt = fixedInstant,
            ),
        )

        assertTrue(result is CreateTransactionResult.Invalid)
        val errors = (result as CreateTransactionResult.Invalid).errors
        assertEquals(listOf(TransactionValidationError.AmountMustBePositive), errors)
        assertTrue(transactionRepository.saved.isEmpty())
    }

    @Test
    fun `CP-02 importe negativo rechaza movimiento y no inserta registro`() = runTest {
        val result = useCase(
            CreateTransactionCommand(
                type = TransactionType.EXPENSE,
                amountMinor = -500L,
                categoryId = foodCategory.id,
                occurredAt = fixedInstant,
            ),
        )

        assertTrue(result is CreateTransactionResult.Invalid)
        val errors = (result as CreateTransactionResult.Invalid).errors
        assertEquals(listOf(TransactionValidationError.AmountMustBePositive), errors)
        assertTrue(transactionRepository.saved.isEmpty())
    }

    @Test
    fun `CP-01 sin categoria (null) bloquea guardado`() = runTest {
        val result = useCase(
            CreateTransactionCommand(
                type = TransactionType.EXPENSE,
                amountMinor = 4500L,
                categoryId = null,
                occurredAt = fixedInstant,
            ),
        )

        assertTrue(result is CreateTransactionResult.Invalid)
        val errors = (result as CreateTransactionResult.Invalid).errors
        assertEquals(listOf(TransactionValidationError.CategoryRequired), errors)
        assertTrue(transactionRepository.saved.isEmpty())
    }

    @Test
    fun `CP-01 categoria en blanco bloquea guardado`() = runTest {
        val result = useCase(
            CreateTransactionCommand(
                type = TransactionType.EXPENSE,
                amountMinor = 4500L,
                categoryId = "   ",
                occurredAt = fixedInstant,
            ),
        )

        assertTrue(result is CreateTransactionResult.Invalid)
        val errors = (result as CreateTransactionResult.Invalid).errors
        assertEquals(listOf(TransactionValidationError.CategoryRequired), errors)
        assertTrue(transactionRepository.saved.isEmpty())
    }

    @Test
    fun `CP-01 categoria inexistente o inactiva bloquea guardado`() = runTest {
        val missingResult = useCase(
            CreateTransactionCommand(
                type = TransactionType.EXPENSE,
                amountMinor = 4500L,
                categoryId = "no-existe",
                occurredAt = fixedInstant,
            ),
        )
        assertEquals(
            CreateTransactionResult.Invalid(listOf(TransactionValidationError.CategoryNotFound)),
            missingResult,
        )

        val inactiveResult = useCase(
            CreateTransactionCommand(
                type = TransactionType.EXPENSE,
                amountMinor = 4500L,
                categoryId = inactiveCategory.id,
                occurredAt = fixedInstant,
            ),
        )
        assertEquals(
            CreateTransactionResult.Invalid(listOf(TransactionValidationError.CategoryNotFound)),
            inactiveResult,
        )
        assertTrue(transactionRepository.saved.isEmpty())
    }

    @Test
    fun `categoria de ingreso no se acepta para gasto`() = runTest {
        val result = useCase(
            CreateTransactionCommand(
                type = TransactionType.EXPENSE,
                amountMinor = 2500L,
                categoryId = incomeCategory.id,
                occurredAt = fixedInstant,
            ),
        )

        assertEquals(
            CreateTransactionResult.Invalid(listOf(TransactionValidationError.CategoryTypeMismatch)),
            result,
        )
        assertTrue(transactionRepository.saved.isEmpty())
    }

    @Test
    fun `moneda distinta de MXN es rechazada`() = runTest {
        val result = useCase(
            CreateTransactionCommand(
                type = TransactionType.EXPENSE,
                amountMinor = 1000L,
                categoryId = foodCategory.id,
                occurredAt = fixedInstant,
                currencyCode = "USD",
            ),
        )

        assertEquals(
            CreateTransactionResult.Invalid(
                listOf(TransactionValidationError.UnsupportedCurrency("USD")),
            ),
            result,
        )
        assertTrue(transactionRepository.saved.isEmpty())
    }

    @Test
    fun `multiples errores se reportan juntos (CP-01 y CP-02)`() = runTest {
        val result = useCase(
            CreateTransactionCommand(
                type = TransactionType.EXPENSE,
                amountMinor = 0L,
                categoryId = null,
                occurredAt = fixedInstant,
            ),
        )

        assertTrue(result is CreateTransactionResult.Invalid)
        val errors = (result as CreateTransactionResult.Invalid).errors
        assertTrue(TransactionValidationError.AmountMustBePositive in errors)
        assertTrue(TransactionValidationError.CategoryRequired in errors)
        assertTrue(transactionRepository.saved.isEmpty())
    }

    @Test
    fun `caso valido guarda movimiento con UUID, MXN, PENDING y version 1`() = runTest {
        val occurredAt = Instant.parse("2026-12-04T12:00:00Z")
        val result = useCase(
            CreateTransactionCommand(
                type = TransactionType.EXPENSE,
                amountMinor = 12550L,
                categoryId = foodCategory.id,
                occurredAt = occurredAt,
                paymentMethodId = "pm-cash",
                description = "  Comida en cafetería UPIICSA  ",
            ),
        )

        assertTrue(result is CreateTransactionResult.Success)
        val tx = (result as CreateTransactionResult.Success).transaction
        assertEquals(1, transactionRepository.saved.size)
        assertEquals(tx, transactionRepository.saved.single())
        assertEquals(generatedUuid, tx.id)
        // Verifica formato UUID válido
        assertEquals(generatedUuid, UUID.fromString(tx.id).toString())
        assertNull(tx.userId)
        assertEquals(TransactionType.EXPENSE, tx.type)
        assertEquals(12550L, tx.amountMinor)
        assertEquals(Currency.MXN, tx.currency)
        assertEquals(foodCategory.id, tx.categoryId)
        assertEquals("pm-cash", tx.paymentMethodId)
        assertEquals(occurredAt, tx.occurredAt)
        assertEquals("Comida en cafetería UPIICSA", tx.description)
        assertEquals(1, tx.version)
        assertEquals(fixedInstant, tx.createdAt)
        assertEquals(fixedInstant, tx.updatedAt)
        assertNull(tx.deletedAt)
        assertEquals(SyncStatus.PENDING, tx.syncStatus)
    }

    private class FakeTransactionRepository : TransactionRepository {
        val saved = mutableListOf<Transaction>()

        override fun observeTransactionDetails(): Flow<List<TransactionDetail>> =
            MutableStateFlow(emptyList())

        override fun observeExpenseTotal(range: DateRange, categoryId: String?): Flow<Long> =
            MutableStateFlow(0L)

        override suspend fun save(transaction: Transaction) {
            saved += transaction
        }
    }

    private class FakeCategoryRepository(
        private val categories: List<Category>,
    ) : CategoryRepository {
        override fun observeActiveCategories(type: CategoryType?): Flow<List<Category>> =
            MutableStateFlow(categories).map { list ->
                list.filter { it.isActive && (type == null || it.type == type) }
            }

        override suspend fun getById(id: String): Category? = categories.firstOrNull { it.id == id }
    }
}
