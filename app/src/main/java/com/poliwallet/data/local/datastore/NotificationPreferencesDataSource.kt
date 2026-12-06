package com.poliwallet.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.poliwallet.domain.calculation.BudgetThresholdEvaluator
import com.poliwallet.domain.model.NotificationPreferences
import com.poliwallet.domain.model.QuietHours
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private val alertsEnabledKey = booleanPreferencesKey("budget_alerts_enabled")
    private val thresholdsKey = stringSetPreferencesKey("budget_alert_thresholds")
    private val quietEnabledKey = booleanPreferencesKey("quiet_hours_enabled")
    private val quietStartKey = intPreferencesKey("quiet_hours_start_minute")
    private val quietEndKey = intPreferencesKey("quiet_hours_end_minute")

    val preferences: Flow<NotificationPreferences> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            val defaults = NotificationPreferences()
            val maxMinute = QuietHours.MINUTES_PER_DAY - 1
            NotificationPreferences(
                budgetAlertsEnabled = prefs[alertsEnabledKey] ?: defaults.budgetAlertsEnabled,
                // Si la clave no existe se usan los umbrales iniciales; si existe vacía, el usuario los apagó todos.
                enabledThresholds = prefs[thresholdsKey]
                    ?.mapNotNull { it.toIntOrNull() }
                    ?.filter { it in BudgetThresholdEvaluator.MIN_THRESHOLD..BudgetThresholdEvaluator.MAX_THRESHOLD }
                    ?.toSet()
                    ?: defaults.enabledThresholds,
                quietHours = QuietHours(
                    enabled = prefs[quietEnabledKey] ?: defaults.quietHours.enabled,
                    startMinuteOfDay = (prefs[quietStartKey] ?: defaults.quietHours.startMinuteOfDay)
                        .coerceIn(0, maxMinute),
                    endMinuteOfDay = (prefs[quietEndKey] ?: defaults.quietHours.endMinuteOfDay)
                        .coerceIn(0, maxMinute),
                ),
            )
        }

    suspend fun setBudgetAlertsEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[alertsEnabledKey] = enabled }
    }

    suspend fun setEnabledThresholds(thresholds: Set<Int>) {
        val valid = thresholds
            .filter { it in BudgetThresholdEvaluator.MIN_THRESHOLD..BudgetThresholdEvaluator.MAX_THRESHOLD }
            .map { it.toString() }
            .toSet()
        dataStore.edit { prefs -> prefs[thresholdsKey] = valid }
    }

    suspend fun setQuietHours(quietHours: QuietHours) {
        dataStore.edit { prefs ->
            prefs[quietEnabledKey] = quietHours.enabled
            prefs[quietStartKey] = quietHours.startMinuteOfDay
            prefs[quietEndKey] = quietHours.endMinuteOfDay
        }
    }
}