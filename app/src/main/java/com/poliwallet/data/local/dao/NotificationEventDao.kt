package com.poliwallet.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.poliwallet.data.local.entity.NotificationEventEntity
import java.time.LocalDate

@Dao
interface NotificationEventDao {

    /** Ignora duplicados: el índice único ya garantiza un solo aviso por umbral y periodo. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<NotificationEventEntity>)

    @Query(
        """
        SELECT threshold_percent FROM notification_events
        WHERE budget_id = :budgetId AND period_start = :periodStart
        """,
    )
    suspend fun getNotifiedThresholds(budgetId: String, periodStart: LocalDate): List<Int>
}