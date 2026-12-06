package com.poliwallet.presentation.feature.analytics

import androidx.compose.runtime.Composable
import com.poliwallet.R
import com.poliwallet.presentation.components.PlaceholderScreen

@Composable
fun AnalyticsScreen() {
    PlaceholderScreen(
        titleRes = R.string.analytics_title,
        subtitleRes = R.string.analytics_placeholder_subtitle,
        iconRes = R.drawable.ic_insights,
    )
}
