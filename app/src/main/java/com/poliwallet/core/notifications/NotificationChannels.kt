package com.poliwallet.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.poliwallet.R

object NotificationChannels {

    const val BUDGET_ALERTS: String = "budget_alerts"

    /** Crea los canales de la app. Es idempotente: repetirlo no cambia lo que el usuario ya configuró. */
    fun ensureChannels(context: Context) {
        val channel = NotificationChannel(
            BUDGET_ALERTS,
            context.getString(R.string.notif_channel_budget_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notif_channel_budget_description)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}