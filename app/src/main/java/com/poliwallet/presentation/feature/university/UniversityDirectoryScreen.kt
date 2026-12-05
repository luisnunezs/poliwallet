package com.poliwallet.presentation.feature.university

import androidx.compose.runtime.Composable
import com.poliwallet.R
import com.poliwallet.presentation.components.PlaceholderScreen

@Composable
fun UniversityDirectoryScreen(
    onNavigateBack: () -> Unit,
) {
    PlaceholderScreen(
        titleRes = R.string.university_title,
        subtitleRes = R.string.university_placeholder_subtitle,
        iconRes = R.drawable.ic_school,
        onNavigateBack = onNavigateBack,
    )
}
