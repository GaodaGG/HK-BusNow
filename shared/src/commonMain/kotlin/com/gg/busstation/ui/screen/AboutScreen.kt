package com.gg.busstation.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

private val references = listOf(
    "Google/Gson" to "https://github.com/google/gson/",
    "square/OKHttp3" to "https://github.com/square/okhttp/",
    "Google/Material Design" to "https://material.io/",
    "Baidu/Baidu Location" to "https://lbsyun.baidu.com/location/",
    "noties/Markwon" to "https://github.com/noties/Markwon"
)

@Composable
fun AboutScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "HK BusNow",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Real-time Hong Kong bus arrival times",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text("Open Source References", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        references.forEach { (name, url) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { /* TODO: open URL */ }
                    .padding(vertical = 8.dp)
            ) {
                Text(name, style = MaterialTheme.typography.bodyLarge)
                Text(url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            HorizontalDivider()
        }
    }
}
