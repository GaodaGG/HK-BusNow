package com.gg.busstation.ui.screen

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gg.busstation.InitProgress
import com.gg.busstation.ui.Screen
import com.gg.busstation.viewmodel.SettingsUiState
import com.gg.busstation.viewmodel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

@Suppress("LocalVariableName")
@Composable
fun SettingsScreen(navController: NavController) {
    val viewModel: SettingsViewModel = koinViewModel()
    val _uiState by viewModel.uiState.collectAsState()
    val uiState = _uiState

    var showUpdateDialog by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableStateOf(0) }
    var updateMax by remember { mutableStateOf(0) }
    var updateTip by remember { mutableStateOf("") }
    var showDarkThemeDialog by remember { mutableStateOf(false) }
    var showUpdateCycleDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.dataUpdateEvent.collect { event ->
            when (event) {
                is InitProgress.Start -> showUpdateDialog = true
                is InitProgress.Progress -> {
                    updateProgress = event.current
                    updateMax = event.total
                    updateTip = event.tip
                }
                is InitProgress.Finish -> {
                    showUpdateDialog = false
                }
            }
        }
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Updating data") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$updateProgress / $updateMax")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(updateTip)
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator()
                }
            },
            confirmButton = {}
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        PreferenceCategoryTitle("Theme")
        SwitchPreferenceRow(
            title = "System theme color",
            summary = null,
            checked = uiState.systemThemeColor,
            onCheckedChange = viewModel::setSystemThemeColor
        )
        MenuPreferenceRow(
            title = "Dark theme",
            summary = null,
            value = darkThemeLabel(uiState.darkTheme),
            onClick = { showDarkThemeDialog = true }
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

        PreferenceCategoryTitle("Data")
        MenuPreferenceRow(
            title = "Update cycle",
            summary = "Bus data update interval",
            value = updateCycleLabel(uiState.updateDataCycleDays),
            onClick = { showUpdateCycleDialog = true }
        )
        PreferenceRow(
            title = "Update data now",
            summary = "Update bus data now",
            onClick = viewModel::updateDataNow
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

        PreferenceCategoryTitle("General")
        SwitchPreferenceRow(
            title = "Auto-Check for Updates",
            summary = "Enable or disable automatic detection of new app versions",
            checked = uiState.autoUpdateApp,
            onCheckedChange = viewModel::setAutoUpdateApp
        )
        PreferenceRow(
            title = "Check update now",
            summary = null,
            onClick = { /* TODO: check app update */ }
        )
        PreferenceRow(
            title = "About",
            summary = null,
            onClick = { navController.navigate(Screen.About.route) }
        )
    }

    if (showDarkThemeDialog) {
        val options = listOf("on" to "Always on", "off" to "Always off", "auto" to "Follow system")
        AlertDialog(
            onDismissRequest = { showDarkThemeDialog = false },
            title = { Text("Dark theme") },
            text = {
                Column {
                    options.forEach { (value, label) ->
                        TextButton(
                            onClick = {
                                viewModel.setDarkTheme(value)
                                showDarkThemeDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDarkThemeDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showUpdateCycleDialog) {
        val options = listOf(
            3L to "3 days",
            7L to "1 week",
            15L to "15 days",
            30L to "30 days",
            0L to "Never"
        )
        AlertDialog(
            onDismissRequest = { showUpdateCycleDialog = false },
            title = { Text("Update cycle") },
            text = {
                Column {
                    options.forEach { (days, label) ->
                        TextButton(
                            onClick = {
                                viewModel.setUpdateDataCycle(days)
                                showUpdateCycleDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUpdateCycleDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun PreferenceCategoryTitle(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun PreferenceRow(
    title: String,
    summary: String?,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (summary != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = summary,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SwitchPreferenceRow(
    title: String,
    summary: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (summary != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = summary,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun MenuPreferenceRow(
    title: String,
    summary: String?,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (summary != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = summary,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = value,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun darkThemeLabel(value: String): String = when (value) {
    "on" -> "Always on"
    "off" -> "Always off"
    else -> "Follow system"
}

private fun updateCycleLabel(days: Long): String = when (days) {
    3L -> "3 days"
    7L -> "1 week"
    15L -> "15 days"
    30L -> "30 days"
    else -> "Never"
}
