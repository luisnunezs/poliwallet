package com.poliwallet.core.notifications

import com.poliwallet.domain.notification.BudgetAlertEvaluator
import com.poliwallet.domain.notification.BudgetAlertNotifier
import com.poliwallet.domain.usecase.EvaluateBudgetAlertsUseCase
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationsModule {

    @Binds
    @Singleton
    abstract fun bindBudgetAlertNotifier(
        impl: AndroidBudgetAlertNotifier,
    ): BudgetAlertNotifier

    @Binds
    abstract fun bindBudgetAlertEvaluator(
        impl: EvaluateBudgetAlertsUseCase,
    ): BudgetAlertEvaluator
}