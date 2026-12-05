package com.poliwallet.data.repository

import androidx.room.withTransaction
import com.poliwallet.core.common.IoDispatcher
import com.poliwallet.data.local.PoliWalletDatabase
import com.poliwallet.data.local.dao.SyncOperationDao
import com.poliwallet.data.local.dao.TransactionDao
import com.poliwallet.data.mapper.toDomain
import com.poliwallet.data.mapper.toEntity
import com.poliwallet.data.sync.OutboxOperationFactory
import com.poliwallet.domain.calculation.DateRange
import com.poliwallet.domain.model.SyncEntityType
import com.poliwallet.domain.model.SyncOperationType
import com.poliwallet.domain.model.Transaction
import com.poliwallet.domain.model.TransactionDetail
import com.poliwallet.domain.repository.TransactionRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositorio offline-first de movimientos (DD-02, DD-03, D-07).
 *
 * Toda escritura guarda el movimiento y su operación outbox en UNA sola transacción Room (Regla 4).
 */
@Singleton
class OfflineFirstTransactionRepository @Inject constructor(
    private val database: PoliWalletDatabase,
    private val transactionDao: TransactionDao,
    private val syncOperationDao: SyncOperationDao,
    private val outboxFactory: OutboxOperationFactory,
    private val clock: Clock,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : TransactionRepository {

    override fun observeTransactionDetails(): Flow<List<TransactionDetail>> =
        transactionDao.observeDetails().map { rows -> rows.map { it.toDomain() } }

    override fun observeExpenseTotal(range: DateRange, categoryId: String?): Flow<Long> {
        val zone = clock.zone
        val fromEpochMillis = range.start.atStartOfDay(zone).toInstant().toEpochMilli()
        val toExclusiveEpochMillis = range.endInclusive.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return transactionDao.observeExpenseTotal(
            fromEpochMillis = fromEpochMillis,
            toExclusiveEpochMillis = toExclusiveEpochMillis,
            categoryId = categoryId,
        )
    }

    override suspend fun save(transaction: Transaction) = withContext(ioDispatcher) {
        database.withTransaction {
            val operationType = when {
                transaction.deletedAt != null -> SyncOperationType.DELETE
                transactionDao.exists(transaction.id) -> SyncOperationType.UPDATE
                else -> SyncOperationType.CREATE
            }
            transactionDao.upsert(transaction.toEntity())
            syncOperationDao.insert(
                outboxFactory.create(
                    entityType = SyncEntityType.TRANSACTION,
                    entityId = transaction.id,
                    operationType = operationType,
                ),
            )
        }
    }
}
