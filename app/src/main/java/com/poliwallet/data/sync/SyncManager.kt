package com.poliwallet.data.sync

import android.util.Log
import com.poliwallet.data.local.dao.SyncOperationDao
import com.poliwallet.data.local.dao.TransactionDao
import com.poliwallet.data.remote.SupabaseTransactionApi
import com.poliwallet.domain.model.SyncEntityType
import com.poliwallet.domain.model.SyncReport
import com.poliwallet.domain.model.SyncStatus
import com.poliwallet.domain.repository.SyncRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Despacha la cola outbox (sync_operations) hacia Supabase.
 * PENDING / FAILED_RETRYABLE → SYNCED, o FAILED_RETRYABLE si falla la red o el servidor.
 */
@Singleton
class SyncManager @Inject constructor(
    private val syncOperationDao: SyncOperationDao,
    private val transactionDao: TransactionDao,
    private val api: SupabaseTransactionApi,
) : SyncRepository {

    private val mutex = Mutex()

    override fun observePendingCount(): Flow<Int> = syncOperationDao.observePendingCount()

    override suspend fun requestSync() {
        syncPending()
    }

    override suspend fun syncNow(): SyncReport = syncPending()

    suspend fun syncPending(): SyncReport = withContext(Dispatchers.IO) {
        mutex.withLock {
            val pending = syncOperationDao.getPendingForSync()
            Log.d(TAG, "Iniciando sincronización: ${pending.size} operaciones pendientes")

            var synced = 0
            var failed = 0
            var lastError: String? = null

            for (operation in pending) {
                if (operation.entityType != SyncEntityType.TRANSACTION) continue

                val entity = transactionDao.getById(operation.entityId)
                if (entity == null) {
                    syncOperationDao.updateStatus(
                        operation.operationId,
                        SyncStatus.FAILED_PERMANENT,
                        "Movimiento no encontrado",
                    )
                    continue
                }

                try {
                    api.upsert(entity)
                    syncOperationDao.updateStatus(operation.operationId, SyncStatus.SYNCED, null)
                    transactionDao.updateSyncStatus(entity.id, SyncStatus.SYNCED)
                    synced++
                    Log.d(TAG, "SYNCED operación=${operation.operationId} movimiento=${entity.id}")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    failed++
                    lastError = e.message ?: e.javaClass.simpleName
                    syncOperationDao.updateStatus(operation.operationId, SyncStatus.FAILED_RETRYABLE, lastError)
                    Log.w(TAG, "FAILED_RETRYABLE operación=${operation.operationId}: $lastError")
                }
            }

            SyncReport(synced = synced, failed = failed, lastError = lastError)
        }
    }

    private companion object {
        const val TAG = "PoliWalletSync"
    }
}
