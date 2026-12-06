package com.poliwallet.presentation.navigation

import kotlinx.serialization.Serializable

/** Rutas type-safe de Navigation Compose alineadas con el mapa de navegación (D-04). */
@Serializable
data object HomeRoute

@Serializable
data object MovementsRoute

@Serializable
data object NewMovementRoute

@Serializable
data object BudgetsRoute

@Serializable
data object AnalyticsRoute

@Serializable
data object MoreRoute

@Serializable
data object UniversityRoute

@Serializable
data object NotificationSettingsRoute