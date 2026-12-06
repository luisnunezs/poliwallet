package com.poliwallet.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate

/**
 * Registro de umbrales ya notificados (DD-07, RN-08). Sin FK: referencia local a `budget_id`
 * y sin relación remota, según el SDD. El índice único evita notificar dos veces el mismo
 * umbral de un presupuesto en el mismo periodo.
 */
@Entity(
    tableName = "notification_events",
    indices = [
        Index(value = ["budget_id", "threshold_percent", "period_start"], unique = true),
    ],
)
data class NotificationEventEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "budget_id")
    val budgetId: String,
    @ColumnInfo(name = "threshold_percent")
    val thresholdPercent: Int,
    @ColumnInfo(name = "period_start")
    val periodStart: LocalDate,
    @ColumnInfo(name = "notified_at")
    val notifiedAt: Instant,
)