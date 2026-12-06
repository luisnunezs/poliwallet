package com.poliwallet.data.repository

import com.poliwallet.core.common.IoDispatcher
import com.poliwallet.data.local.dao.NotificationEventDao
import com.poliwallet.data.local.entity.NotificationEventEntity
import com.poliwallet.domain.common.IdGenerator
import com.poliwallet.domain.repository.NotificationEventRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalNotificationEventRepository @Inject constructor(
    private val notificationEventDao: NotificationEventDao,
    private val idGenerator: IdGenerator,
    private val clock: Clock,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : NotificationEventRepository {

    override suspend fun getNotifiedThresholds(budgetId: String, periodStart: LocalDate): Set<Int> =
        withContext(ioDispatcher) {
            notificationEventDao.getNotifiedThresholds(budgetId, periodStart).toSet()
        }

    override suspend fun markNotified(budgetId: String, periodStart: LocalDate, thresholds: Set<Int>) {
        if (thresholds.isEmpty()) return
        withContext(ioDispatcher) {
            val now = clock.instant()
            notificationEventDao.insertAll(
                thresholds.map { threshold ->
                    NotificationEventEntity(
                        id = idGenerator.newId(),
                        budgetId = budgetId,
                        thresholdPercent = threshold,
                        periodStart = periodStart,
                        notifiedAt = now,
                    )
                },
            )
        }
    }
}