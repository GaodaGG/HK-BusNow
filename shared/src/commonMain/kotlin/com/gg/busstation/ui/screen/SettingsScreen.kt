package com.gg.busstation.ui.screen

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
import androidx.compose.material3.Button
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
import androidx.navigation.NavController
import com.gg.busstation.InitProgress
import com.gg.busstation.ui.Screen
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
            .padding(16.dp)
    ) {
        Text("Theme", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Auto update app", modifier = Modifier.weight(1f))
            Switch(
                checked = uiState.autoUpdateApp,
                onCheckedChange = viewModel::setAutoUpdateApp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text("Data", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = viewModel::updateDataNow,
            enabled = !uiState.isUpdatingData,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Update data now")
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text("General", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { navController.navigate(Screen.About.route) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("About")
        }
    }
}
