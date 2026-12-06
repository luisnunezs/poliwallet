package com.poliwallet.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.poliwallet.data.local.converter.Converters
import com.poliwallet.data.local.dao.BudgetDao
import com.poliwallet.data.local.dao.CategoryDao
import com.poliwallet.data.local.dao.NotificationEventDao
import com.poliwallet.data.local.dao.PaymentMethodDao
import com.poliwallet.data.local.dao.ReceiptDao
import com.poliwallet.data.local.dao.SyncOperationDao
import com.poliwallet.data.local.dao.TransactionDao
import com.poliwallet.data.local.entity.BudgetEntity
import com.poliwallet.data.local.entity.CategoryEntity
import com.poliwallet.data.local.entity.FinancialTransactionEntity
import com.poliwallet.data.local.entity.NotificationEventEntity
import com.poliwallet.data.local.entity.PaymentMethodEntity
import com.poliwallet.data.local.entity.ReceiptEntity
import com.poliwallet.data.local.entity.SyncOperationEntity

@Database(
    entities = [
        CategoryEntity::class,
        PaymentMethodEntity::class,
        FinancialTransactionEntity::class,
        BudgetEntity::class,
        ReceiptEntity::class,
        SyncOperationEntity::class,
        NotificationEventEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class PoliWalletDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun paymentMethodDao(): PaymentMethodDao
    abstract fun budgetDao(): BudgetDao
    abstract fun receiptDao(): ReceiptDao
    abstract fun syncOperationDao(): SyncOperationDao
    abstract fun notificationEventDao(): NotificationEventDao

    companion object {
        const val DATABASE_NAME = "poliwallet.db"
    }
}