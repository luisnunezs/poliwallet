package com.poliwallet.core.database

import android.content.Context
import androidx.room.Room
import com.poliwallet.data.local.PoliWalletDatabase
import com.poliwallet.data.local.dao.BudgetDao
import com.poliwallet.data.local.dao.CategoryDao
import com.poliwallet.data.local.dao.NotificationEventDao
import com.poliwallet.data.local.dao.PaymentMethodDao
import com.poliwallet.data.local.dao.ReceiptDao
import com.poliwallet.data.local.dao.SyncOperationDao
import com.poliwallet.data.local.dao.TransactionDao
import com.poliwallet.data.local.migration.PoliWalletMigrations
import com.poliwallet.data.local.seed.SeedDatabaseCallback
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        clock: Clock,
    ): PoliWalletDatabase = Room.databaseBuilder(
        context,
        PoliWalletDatabase::class.java,
        PoliWalletDatabase.DATABASE_NAME,
    )
        .addCallback(SeedDatabaseCallback(clock))
        .addMigrations(*PoliWalletMigrations.ALL)
        .build()

    @Provides
    fun provideTransactionDao(db: PoliWalletDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideCategoryDao(db: PoliWalletDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun providePaymentMethodDao(db: PoliWalletDatabase): PaymentMethodDao = db.paymentMethodDao()

    @Provides
    fun provideBudgetDao(db: PoliWalletDatabase): BudgetDao = db.budgetDao()

    @Provides
    fun provideReceiptDao(db: PoliWalletDatabase): ReceiptDao = db.receiptDao()

    @Provides
    fun provideSyncOperationDao(db: PoliWalletDatabase): SyncOperationDao = db.syncOperationDao()

    @Provides
    fun provideNotificationEventDao(db: PoliWalletDatabase): NotificationEventDao = db.notificationEventDao()
}