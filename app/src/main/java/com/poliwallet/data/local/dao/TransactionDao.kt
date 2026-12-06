package com.poliwallet.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Upsert
import com.poliwallet.data.local.entity.FinancialTransactionEntity
import com.poliwallet.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow

data class TransactionDetailRow(
    @Embedded
    val transaction: FinancialTransactionEntity,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "category_system_key")
    val categorySystemKey: String?,
    @ColumnInfo(name = "category_icon")
    val categoryIcon: String,
    @ColumnInfo(name = "payment_method_name")
    val paymentMethodName: String?,
    @ColumnInfo(name = "payment_method_system_key")
    val paymentMethodSystemKey: String?,
)

@Dao
interface TransactionDao {

    @Upsert
    suspend fun upsert(entity: FinancialTransactionEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM financial_transactions WHERE id = :id)")
    suspend fun exists(id: String): Boolean

    @Query(
        """
        SELECT t.*,
               c.name AS category_name,
               c.system_key AS category_system_key,
               c.icon AS category_icon,
               pm.name AS payment_method_name,
               pm.system_key AS payment_method_system_key
        FROM financial_transactions t
        INNER JOIN categories c ON c.id = t.category_id
        LEFT JOIN payment_methods pm ON pm.id = t.payment_method_id
        WHERE t.deleted_at IS NULL
        ORDER BY t.occurred_at DESC, t.created_at DESC
        """,
    )
    fun observeDetails(): Flow<List<TransactionDetailRow>>

    @Query(
        """
        SELECT COALESCE(SUM(amount_minor), 0)
        FROM financial_transactions
        WHERE deleted_at IS NULL
          AND type = 'EXPENSE'
          AND occurred_at >= :fromEpochMillis
          AND occurred_at < :toExclusiveEpochMillis
          AND (:categoryId IS NULL OR category_id = :categoryId)
        """,
    )
    fun observeExpenseTotal(
        fromEpochMillis: Long,
        toExclusiveEpochMillis: Long,
        categoryId: String?,
    ): Flow<Long>

    @Query("SELECT COUNT(*) FROM financial_transactions WHERE deleted_at IS NULL")
    suspend fun countActive(): Int

    // ---- Nuevos: usados por SyncManager para la sincronización con la nube ----

    @Query("SELECT * FROM financial_transactions WHERE id = :id")
    suspend fun getById(id: String): FinancialTransactionEntity?

    @Query("UPDATE financial_transactions SET sync_status = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: SyncStatus)
}