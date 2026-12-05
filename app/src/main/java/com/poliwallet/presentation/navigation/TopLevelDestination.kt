package com.poliwallet.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.poliwallet.R

/** Cinco destinos de la barra de navegación inferior según D-04. */
enum class TopLevelDestination(
    val route: Any,
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int,
) {
    HOME(
        route = HomeRoute,
        labelRes = R.string.nav_home,
        iconRes = R.drawable.ic_home,
    ),
    MOVEMENTS(
        route = MovementsRoute,
        labelRes = R.string.nav_movements,
        iconRes = R.drawable.ic_receipt_long,
    ),
    BUDGETS(
        route = BudgetsRoute,
        labelRes = R.string.nav_budgets,
        iconRes = R.drawable.ic_savings,
    ),
    ANALYTICS(
        route = AnalyticsRoute,
        labelRes = R.string.nav_analytics,
        iconRes = R.drawable.ic_insights,
    ),
    MORE(
        route = MoreRoute,
        labelRes = R.string.nav_more,
        iconRes = R.drawable.ic_more_horiz,
    ),
}
