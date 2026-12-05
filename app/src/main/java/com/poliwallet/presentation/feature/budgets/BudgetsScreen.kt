package com.poliwallet.presentation.feature.budgets

import androidx.compose.runtime.Composable
import com.poliwallet.R
import com.poliwallet.presentation.components.PlaceholderScreen

@Composable
fun BudgetsScreen() {
    PlaceholderScreen(
        titleRes = R.string.budgets_title,
        subtitleRes = R.string.budgets_placeholder_subtitle,
        iconRes = R.drawable.ic_savings,
    )
}
