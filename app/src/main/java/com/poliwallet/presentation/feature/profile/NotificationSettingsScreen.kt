package com.poliwallet.presentation.feature.profile

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poliwallet.R

private enum class QuietTimeTarget { START, END }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: NotificationSettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Estado del permiso/bloqueo a nivel sistema; se refresca al volver de los ajustes.
    var systemAllowed by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    var permissionDenied by rememberSaveable { mutableStateOf(false) }
    var editingTime by rememberSaveable { mutableStateOf<QuietTimeTarget?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        systemAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        systemAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (granted) {
            permissionDenied = false
            viewModel.onAlertsToggled(true)
        } else {
            permissionDenied = true
        }
    }

    fun onAlertsSwitch(checked: Boolean) {
        when {
            !checked -> viewModel.onAlertsToggled(false)
            systemAllowed -> viewModel.onAlertsToggled(true)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else -> viewModel.onAlertsToggled(true)
        }
    }

    fun openSystemSettings() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        context.startActivity(intent)
    }

    val showBlockedBanner = !systemAllowed && (state.alertsEnabled || permissionDenied)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.notif_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.nav_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (!state.isLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showBlockedBanner) {
                    BlockedBanner(onOpenSettings = ::openSystemSettings)
                }

                SettingToggleRow(
                    title = stringResource(R.string.notif_settings_alerts_title),
                    subtitle = stringResource(R.string.notif_settings_alerts_subtitle),
                    checked = state.alertsEnabled,
                    onCheckedChange = ::onAlertsSwitch,
                )

                HorizontalDivider()

                Text(
                    text = stringResource(R.string.notif_settings_thresholds_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SELECTABLE_THRESHOLDS.forEach { threshold ->
                        FilterChip(
                            selected = threshold in state.selectedThresholds,
                            onClick = { viewModel.onThresholdToggled(threshold) },
                            enabled = state.alertsEnabled,
                            label = {
                                Text(text = stringResource(R.string.notif_settings_threshold_option, threshold))
                            },
                        )
                    }
                }
                if (state.alertsEnabled && state.selectedThresholds.isEmpty()) {
                    Text(
                        text = stringResource(R.string.notif_settings_thresholds_empty_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()

                SettingToggleRow(
                    title = stringResource(R.string.notif_settings_quiet_title),
                    subtitle = stringResource(R.string.notif_settings_quiet_subtitle),
                    checked = state.quietEnabled,
                    onCheckedChange = viewModel::onQuietEnabledChanged,
                )
                TimeRow(
                    label = stringResource(R.string.notif_settings_quiet_from),
                    time = state.quietStartLabel,
                    enabled = state.quietEnabled,
                    onClick = { editingTime = QuietTimeTarget.START },
                )
                TimeRow(
                    label = stringResource(R.string.notif_settings_quiet_to),
                    time = state.quietEndLabel,
                    enabled = state.quietEnabled,
                    onClick = { editingTime = QuietTimeTarget.END },
                )
            }
        }
    }

    editingTime?.let { target ->
        val initialMinute = when (target) {
            QuietTimeTarget.START -> state.quietStartMinute
            QuietTimeTarget.END -> state.quietEndMinute
        }
        TimePickerDialog(
            initialMinuteOfDay = initialMinute,
            onDismiss = { editingTime = null },
            onConfirm = { hour, minute ->
                when (target) {
                    QuietTimeTarget.START -> viewModel.onQuietStartChanged(hour, minute)
                    QuietTimeTarget.END -> viewModel.onQuietEndChanged(hour, minute)
                }
                editingTime = null
            },
        )
    }
}

@Composable
private fun BlockedBanner(onOpenSettings: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.notif_settings_blocked_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Text(
                text = stringResource(R.string.notif_settings_blocked_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            TextButton(onClick = onOpenSettings) {
                Text(text = stringResource(R.string.notif_settings_open_system))
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier
            .weight(1f)
            .padding(end = 16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun TimeRow(
    label: String,
    time: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            },
        )
        TextButton(onClick = onClick, enabled = enabled) {
            Text(text = time, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialMinuteOfDay: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    val timeState = rememberTimePickerState(
        initialHour = initialMinuteOfDay / 60,
        initialMinute = initialMinuteOfDay % 60,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { TimePicker(state = timeState) },
        confirmButton = {
            TextButton(onClick = { onConfirm(timeState.hour, timeState.minute) }) {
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