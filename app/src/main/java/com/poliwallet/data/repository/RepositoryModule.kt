package com.poliwallet.data.repository

import com.poliwallet.domain.repository.BudgetRepository
import com.poliwallet.domain.repository.CategoryRepository
import com.poliwallet.domain.repository.NotificationEventRepository
import com.poliwallet.domain.repository.NotificationPreferencesRepository
import com.poliwallet.domain.repository.PaymentMethodRepository
import com.poliwallet.domain.repository.SyncRepository
import com.poliwallet.data.sync.SyncManager
import com.poliwallet.domain.repository.TransactionRepository
import com.poliwallet.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Enlaza las implementaciones locales (Room + DataStore) con los contratos de `domain/repository`.
 * AuthRepository, ReceiptRepository y AssistantRepository quedan sin binding
 * hasta sus respectivas fases.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: OfflineFirstTransactionRepository,
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(
        impl: OfflineFirstBudgetRepository,
    ): BudgetRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: LocalCategoryRepository,
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindPaymentMethodRepository(
        impl: LocalPaymentMethodRepository,
    ): PaymentMethodRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: DataStoreUserPreferencesRepository,
    ): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindNotificationEventRepository(
        impl: LocalNotificationEventRepository,
    ): NotificationEventRepository

    @Binds
    @Singleton
    abstract fun bindNotificationPreferencesRepository(
        impl: DataStoreNotificationPreferencesRepository,
    ): NotificationPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindSyncRepository(
        impl: SyncManager,
    ): SyncRepository
}
