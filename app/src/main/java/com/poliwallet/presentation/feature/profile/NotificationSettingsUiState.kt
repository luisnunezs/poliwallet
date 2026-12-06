package com.poliwallet.presentation.feature.profile

/** Porcentajes que el usuario puede activar. Los iniciales (50, 75, 90, 100) vienen del SDD. */
val SELECTABLE_THRESHOLDS: List<Int> = listOf(25, 50, 75, 80, 90, 100)

data class NotificationSettingsUiState(
    val isLoaded: Boolean = false,
    val alertsEnabled: Boolean = false,
    val selectedThresholds: Set<Int> = emptySet(),
    val quietEnabled: Boolean = false,
    val quietStartMinute: Int = 22 * 60,
    val quietEndMinute: Int = 7 * 60,
    val quietStartLabel: String = "",
    val quietEndLabel: String = "",
)