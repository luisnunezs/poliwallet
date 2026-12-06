package com.poliwallet.presentation.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poliwallet.domain.model.QuietHours
import com.poliwallet.domain.usecase.GetNotificationPreferencesUseCase
import com.poliwallet.domain.usecase.SetAlertThresholdsUseCase
import com.poliwallet.domain.usecase.SetBudgetAlertsEnabledUseCase
import com.poliwallet.domain.usecase.SetQuietHoursUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class NotificationSettingsViewModel @Inject constructor(
    getPreferences: GetNotificationPreferencesUseCase,
    private val setAlertsEnabled: SetBudgetAlertsEnabledUseCase,
    private val setThresholds: SetAlertThresholdsUseCase,
    private val setQuietHours: SetQuietHoursUseCase,
) : ViewModel() {

    val uiState: StateFlow<NotificationSettingsUiState> = getPreferences()
        .map { prefs ->
            NotificationSettingsUiState(
                isLoaded = true,
                alertsEnabled = prefs.budgetAlertsEnabled,
                selectedThresholds = prefs.enabledThresholds,
                quietEnabled = prefs.quietHours.enabled,
                quietStartMinute = prefs.quietHours.startMinuteOfDay,
                quietEndMinute = prefs.quietHours.endMinuteOfDay,
                quietStartLabel = formatMinuteOfDay(prefs.quietHours.startMinuteOfDay),
                quietEndLabel = formatMinuteOfDay(prefs.quietHours.endMinuteOfDay),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NotificationSettingsUiState(),
        )

    fun onAlertsToggled(enabled: Boolean) {
        launchSafely { setAlertsEnabled(enabled) }
    }

    fun onThresholdToggled(threshold: Int) {
        val current = uiState.value.selectedThresholds
        val updated = if (threshold in current) current - threshold else current + threshold
        launchSafely { setThresholds(updated) }
    }

    fun onQuietEnabledChanged(enabled: Boolean) {
        updateQuietHours { it.copy(enabled = enabled) }
    }

    fun onQuietStartChanged(hour: Int, minute: Int) {
        updateQuietHours { it.copy(startMinuteOfDay = hour * 60 + minute) }
    }

    fun onQuietEndChanged(hour: Int, minute: Int) {
        updateQuietHours { it.copy(endMinuteOfDay = hour * 60 + minute) }
    }

    private fun updateQuietHours(transform: (QuietHours) -> QuietHours) {
        val state = uiState.value
        val current = QuietHours(
            enabled = state.quietEnabled,
            startMinuteOfDay = state.quietStartMinute,
            endMinuteOfDay = state.quietEndMinute,
        )
        launchSafely { setQuietHours(transform(current)) }
    }

    private fun launchSafely(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Si DataStore falla al escribir, la pantalla conserva el valor anterior.
            }
        }
    }

    private fun formatMinuteOfDay(minuteOfDay: Int): String =
        LocalTime.of(minuteOfDay / 60, minuteOfDay % 60).format(DateTimeFormatter.ofPattern("HH:mm"))
}