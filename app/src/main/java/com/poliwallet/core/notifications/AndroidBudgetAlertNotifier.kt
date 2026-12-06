package com.poliwallet.core.notifications

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.poliwallet.R
import com.poliwallet.core.util.MoneyFormatter
import com.poliwallet.domain.model.BudgetAlert
import com.poliwallet.domain.notification.BudgetAlertNotifier
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Muestra las alertas de presupuesto como notificaciones de Android. Una alerta nueva del mismo
 * presupuesto reemplaza a la anterior (mismo id), para no saturar al usuario (D-10).
 */
@Singleton
class AndroidBudgetAlertNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) : BudgetAlertNotifier {

    override fun canNotify(): Boolean {
        val manager = NotificationManagerCompat.from(context)
        // En Android 13+ devuelve false si falta el permiso POST_NOTIFICATIONS.
        if (!manager.areNotificationsEnabled()) return false
        val channel = manager.getNotificationChannel(NotificationChannels.BUDGET_ALERTS)
        return channel == null || channel.importance != NotificationManager.IMPORTANCE_NONE
    }

    @SuppressLint("MissingPermission") // El permiso se comprueba en canNotify().
    override fun notify(alert: BudgetAlert) {
        if (!canNotify()) return

        val text = buildText(alert)
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = launchIntent?.let {
            PendingIntent.getActivity(
                context,
                0,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        val notification = NotificationCompat.Builder(context, NotificationChannels.BUDGET_ALERTS)
            .setSmallIcon(R.drawable.ic_savings)
            .setContentTitle(context.getString(R.string.notif_budget_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context).notify(alert.budgetId.hashCode(), notification)
    }

    private fun buildText(alert: BudgetAlert): String {
        val name = budgetName(alert)
        val spent = MoneyFormatter.formatMxn(alert.spentMinor)
        val limit = MoneyFormatter.formatMxn(alert.limitMinor)
        return when {
            alert.spentMinor > alert.limitMinor ->
                context.getString(R.string.notif_budget_text_exceeded, name, spent, limit)

            alert.thresholdPercent >= 100 ->
                context.getString(R.string.notif_budget_text_limit, name, spent, limit)

            else ->
                context.getString(R.string.notif_budget_text_threshold, name, alert.usedPercent, spent, limit)
        }
    }

    private fun budgetName(alert: BudgetAlert): String {
        if (alert.isGeneral) return context.getString(R.string.budgets_general_label)
        val labelRes = categoryLabelRes(alert.categorySystemKey)
        return when {
            labelRes != null -> context.getString(labelRes)
            !alert.categoryName.isNullOrBlank() -> alert.categoryName
            else -> context.getString(R.string.budgets_category_unavailable)
        }
    }

    // Misma correspondencia que CatalogLabels (presentation). Se duplica aquí a propósito para que
    // core/ no dependa de presentation/; conviene unificarla cuando se mueva a un lugar común.
    private fun categoryLabelRes(systemKey: String?): Int? = when (systemKey) {
        "food" -> R.string.category_food
        "transport" -> R.string.category_transport
        "school" -> R.string.category_school
        "entertainment" -> R.string.category_entertainment
        "health" -> R.string.category_health
        "other" -> R.string.category_other
        "income" -> R.string.category_income
        else -> null
    }
}