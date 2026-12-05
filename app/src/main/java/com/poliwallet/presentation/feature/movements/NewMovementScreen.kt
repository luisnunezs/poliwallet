package com.poliwallet.presentation.feature.movements

import androidx.compose.runtime.Composable
import com.poliwallet.R
import com.poliwallet.presentation.components.PlaceholderScreen

@Composable
fun NewMovementScreen(
    onNavigateBack: () -> Unit,
) {
    PlaceholderScreen(
        titleRes = R.string.new_movement_title,
        subtitleRes = R.string.placeholder_coming_soon,
        iconRes = R.drawable.ic_add,
        onNavigateBack = onNavigateBack,
    )
}
