package com.poliwallet.data.repository

import androidx.room.withTransaction
import com.poliwallet.core.common.IoDispatcher
import com.poliwallet.data.local.PoliWalletDatabase
import com.poliwallet.data.local.dao.BudgetDao
import com.poliwallet.data.local.dao.SyncOperationDao
import com.poliwallet.data.mapper.toDomain
import com.poliwallet.data.mapper.toEntity
import com.poliwallet.data.sync.OutboxOperationFactory
import com.poliwallet.domain.model.Budget
import com.poliwallet.domain.model.SyncEntityType
import com.poliwallet.domain.model.SyncOperationType
import com.poliwallet.domain.repository.BudgetRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Repositorio offline-first de presupuestos; escribe presupuesto + outbox en una transacción Room. */
@Singleton
class OfflineFirstBudgetRepository @Inject constructor(
    private val database: PoliWalletDatabase,
    private val budgetDao: BudgetDao,
    private val syncOperationDao: SyncOperationDao,
    private val outboxFactory: OutboxOperationFactory,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BudgetRepository {

    override fun observeBudgets(): Flow<List<Budget>> =
        budgetDao.observeActive().map { entities -> entities.map { it.toDomain() } }

    override fun observeBudget(id: String): Flow<Budget?> =
        budgetDao.observeById(id).map { it?.toDomain() }

    override suspend fun save(budget: Budget) = withContext(ioDispatcher) {
        database.withTransaction {
            val operationType = when {
                budget.deletedAt != null -> SyncOperationType.DELETE
                budgetDao.exists(budget.id) -> SyncOperationType.UPDATE
                else -> SyncOperationType.CREATE
            }
            budgetDao.upsert(budget.toEntity())
            syncOperationDao.insert(
                outboxFactory.create(
                    entityType = SyncEntityType.BUDGET,
                    entityId = budget.id,
                    operationType = operationType,
                ),
            )
        }
    }
}
