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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poliwallet.R
import com.poliwallet.domain.model.UserRole

/** Destino "Más" según D-04: Perfil y configuración, Notificaciones/Sync y Directorio UPIICSA. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    onOpenUniversityDirectory: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    viewModel: MoreViewModel = hiltViewModel(),
) {
    val role by viewModel.role.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()
    var showPinDialog by rememberSaveable { mutableStateOf(false) }
    val roleText = stringResource(
        if (role == UserRole.ADMIN) R.string.role_admin else R.string.role_student,
    )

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
            // Perfil: todos entran como Estudiante. El acceso de administrador del directorio
            // está protegido con PIN y solo lo usa el equipo que administra el catálogo (DD-08).
            ListItem(
                supportingContent = {
                    Text(text = stringResource(R.string.role_current, roleText))
                },
                trailingContent = {
                    if (role == UserRole.ADMIN) {
                        TextButton(onClick = viewModel::onExitAdminMode) {
                            Text(text = stringResource(R.string.role_exit_admin))
                        }
                    } else {
                        TextButton(onClick = { showPinDialog = true }) {
                            Text(text = stringResource(R.string.role_admin_access))
                        }
                    }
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

    if (showPinDialog) {
        AdminPinDialog(
            showError = pinError,
            onDismiss = {
                showPinDialog = false
                viewModel.onPinDialogDismissed()
            },
            onConfirm = { pin ->
                viewModel.onAdminPinSubmitted(pin) { showPinDialog = false }
            },
        )
    }
}

@Composable
private fun AdminPinDialog(
    showError: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var pin by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.role_admin_access)) },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it },
                label = { Text(text = stringResource(R.string.role_pin_label)) },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text(text = stringResource(R.string.role_pin_error)) }
                } else {
                    null
                },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(pin) }, enabled = pin.isNotBlank()) {
                Text(text = stringResource(R.string.action_accept))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}
