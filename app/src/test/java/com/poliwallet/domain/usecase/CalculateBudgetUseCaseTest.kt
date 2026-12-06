package com.poliwallet.domain.usecase

import com.poliwallet.domain.calculation.DateRange
import com.poliwallet.domain.model.Budget
import com.poliwallet.domain.model.BudgetPeriodType
import com.poliwallet.domain.model.Transaction
import com.poliwallet.domain.model.TransactionDetail
import com.poliwallet.domain.repository.BudgetRepository
import com.poliwallet.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class CalculateBudgetUseCaseTest {

    private val fixedInstant = Instant.parse("2026-12-04T15:00:00Z")
    private val fixedClock = Clock.fixed(fixedInstant, ZoneOffset.UTC)

    @Test
    fun `calcula presupuesto semanal activo combinando limite y gastos del periodo`() = runTest {
        val budget = Budget(
            id = "b-weekly",
            userId = null,
            categoryId = "cat-food",
            amountMinor = 50_000L, // $500.00
            periodType = BudgetPeriodType.WEEKLY,
            startDate = LocalDate.of(2026, 11, 30),
            endDate = null,
            version = 1,
            createdAt = fixedInstant,
            updatedAt = fixedInstant,
            deletedAt = null,
        )
        val budgetRepo = FakeBudgetRepository(listOf(budget))
        val txRepo = FakeExpenseTotalTransactionRepository(spent = 37_500L) // $375.00
        val useCase = CalculateBudgetUseCase(budgetRepo, txRepo, fixedClock)

        val status = useCase("b-weekly").first()

        assertNotNull(status)
        status!!
        assertEquals(LocalDate.of(2026, 11, 30), status.period.start)
        assertEquals(LocalDate.of(2026, 12, 6), status.period.endInclusive)
        assertEquals("cat-food", txRepo.lastCategoryId)
        assertEquals(37_500L, status.spentMinor)
        assertEquals(12_500L, status.remainingMinor)
        assertEquals(75, status.usedPercent)
    }

    @Test
    fun `devuelve null si el presupuesto no existe o tiene borrado logico`() = runTest {
        val deletedBudget = Budget(
            id = "b-deleted",
            userId = null,
            categoryId = null,
            amountMinor = 100_000L,
            periodType = BudgetPeriodType.WEEKLY,
            startDate = LocalDate.of(2026, 11, 30),
            endDate = null,
            version = 1,
            createdAt = fixedInstant,
            updatedAt = fixedInstant,
            deletedAt = fixedInstant,
        )
        val useCase = CalculateBudgetUseCase(
            FakeBudgetRepository(listOf(deletedBudget)),
            FakeExpenseTotalTransactionRepository(0L),
            fixedClock,
        )

        assertNull(useCase("no-existe").first())
        assertNull(useCase("b-deleted").first())
    }

    private class FakeBudgetRepository(items: List<Budget>) : BudgetRepository {
        private val flow = MutableStateFlow(items)
        override fun observeBudgets(): Flow<List<Budget>> = flow
        override fun observeBudget(id: String): Flow<Budget?> =
            flow.map { list -> list.firstOrNull { it.id == id } }
        override suspend fun save(budget: Budget) = Unit
    }

    private class FakeExpenseTotalTransactionRepository(
        private val spent: Long,
    ) : TransactionRepository {
        var lastCategoryId: String? = null
        override fun observeTransactionDetails(): Flow<List<TransactionDetail>> =
            MutableStateFlow(emptyList())
        override fun observeExpenseTotal(range: DateRange, categoryId: String?): Flow<Long> {
            lastCategoryId = categoryId
            return MutableStateFlow(spent)
        }
        override suspend fun save(transaction: Transaction) = Unit
    }
}
