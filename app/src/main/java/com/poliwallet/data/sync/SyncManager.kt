package com.poliwallet.data.sync

import android.util.Log
import com.poliwallet.data.local.dao.SyncOperationDao
import com.poliwallet.data.local.dao.TransactionDao
import com.poliwallet.data.remote.SupabaseTransactionApi
import com.poliwallet.domain.model.SyncEntityType
import com.poliwallet.domain.model.SyncStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManager @Inject constructor(
    private val syncOperationDao: SyncOperationDao,
    private val transactionDao: TransactionDao,
    private val api: SupabaseTransactionApi,
) {
    private val mutex = Mutex()

    suspend fun syncPending() = withContext(Dispatchers.IO) {
        mutex.withLock {
            val pending = syncOperationDao.getPendingForSync()
            Log.d(TAG, "Iniciando sincronización: ${pending.size} operaciones pendientes")
            for (operation in pending) {
                if (operation.entityType != SyncEntityType.TRANSACTION) continue
                val entity = transactionDao.getById(operation.entityId)
                if (entity == null) {
                    syncOperationDao.updateStatus(operation.operationId, SyncStatus.FAILED_PERMANENT, "Movimiento no encontrado")
                    continue
                }
                try {
                    api.upsert(entity)
                    syncOperationDao.updateStatus(operation.operationId, SyncStatus.SYNCED, null)
                    transactionDao.updateSyncStatus(entity.id, SyncStatus.SYNCED)
                    Log.d(TAG, "SYNCED operación=${operation.operationId} movimiento=${entity.id}")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    syncOperationDao.updateStatus(operation.operationId, SyncStatus.FAILED_RETRYABLE, e.message)
                    Log.w(TAG, "FAILED_RETRYABLE operación=${operation.operationId}: ${e.message}")
                }
            }
        }
    }

    private companion object { const val TAG = "PoliWalletSync" }
}