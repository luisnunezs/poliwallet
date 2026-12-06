package com.poliwallet.presentation.feature.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.poliwallet.R

/** Destino "Más" según D-04: Perfil y configuración, Notificaciones/Sync y Directorio UPIICSA. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    onOpenUniversityDirectory: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = stringResource(R.string.more_title)) })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            ListItem(
                supportingContent = { Text(text = stringResource(R.string.more_profile_subtitle)) },
                trailingContent = {
                    Text(
                        text = stringResource(R.string.placeholder_coming_soon),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
            ) {
                Text(text = stringResource(R.string.more_profile_title))
            }
            HorizontalDivider()
            ListItem(
                modifier = Modifier.clickable(onClick = onOpenNotificationSettings),
                supportingContent = { Text(text = stringResource(R.string.more_notifications_subtitle)) },
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                    )
                },
            ) {
                Text(text = stringResource(R.string.more_notifications_title))
            }
            HorizontalDivider()
            ListItem(
                modifier = Modifier.clickable(onClick = onOpenUniversityDirectory),
                supportingContent = { Text(text = stringResource(R.string.more_university_subtitle)) },
                leadingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_school),
                        contentDescription = null,
                    )
                },
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                    )
                },
            ) {
                Text(text = stringResource(R.string.more_university_title))
            }
            HorizontalDivider()
        }
    }
}