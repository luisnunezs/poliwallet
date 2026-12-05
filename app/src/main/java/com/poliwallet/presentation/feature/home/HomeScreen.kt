package com.poliwallet.presentation.feature.home

import androidx.compose.runtime.Composable
import com.poliwallet.R
import com.poliwallet.presentation.components.PlaceholderScreen

@Composable
fun HomeScreen() {
    PlaceholderScreen(
        titleRes = R.string.home_title,
        subtitleRes = R.string.home_placeholder_subtitle,
        iconRes = R.drawable.ic_home,
    )
}
