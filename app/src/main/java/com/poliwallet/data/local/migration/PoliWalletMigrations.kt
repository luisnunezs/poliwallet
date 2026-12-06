package com.poliwallet.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object PoliWalletMigrations {

    /** v1 → v2: agrega `notification_events` (deduplicación de alertas, D-10 / DD-07). */
    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `notification_events` (" +
                        "`id` TEXT NOT NULL, " +
                        "`budget_id` TEXT NOT NULL, " +
                        "`threshold_percent` INTEGER NOT NULL, " +
                        "`period_start` INTEGER NOT NULL, " +
                        "`notified_at` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))",
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS " +
                        "`index_notification_events_budget_id_threshold_percent_period_start` " +
                        "ON `notification_events` (`budget_id`, `threshold_percent`, `period_start`)",
            )
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
}