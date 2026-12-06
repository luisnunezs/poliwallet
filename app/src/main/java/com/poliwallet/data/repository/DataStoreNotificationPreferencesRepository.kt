package com.poliwallet.data.repository

import com.poliwallet.data.local.datastore.NotificationPreferencesDataSource
import com.poliwallet.domain.model.NotificationPreferences
import com.poliwallet.domain.model.QuietHours
import com.poliwallet.domain.repository.NotificationPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreNotificationPreferencesRepository @Inject constructor(
    private val dataSource: NotificationPreferencesDataSource,
) : NotificationPreferencesRepository {

    override val preferences: Flow<NotificationPreferences> = dataSource.preferences

    override suspend fun setBudgetAlertsEnabled(enabled: Boolean) {
        dataSource.setBudgetAlertsEnabled(enabled)
    }

    override suspend fun setEnabledThresholds(thresholds: Set<Int>) {
        dataSource.setEnabledThresholds(thresholds)
    }

    override suspend fun setQuietHours(quietHours: QuietHours) {
        dataSource.setQuietHours(quietHours)
    }
}