package com.gg.busstation.ui.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gg.busstation.data.model.ETA
import com.gg.busstation.data.model.Stop

@Composable
fun StopItem(
    stop: Stop,
    stopNumber: Int,
    fare: String,
    companyCode: String,
    routeId: Int,
    routeSeq: Int,
    getETA: suspend (Int) -> List<ETA>,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var etas by remember { mutableStateOf<List<ETA>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    if (expanded) {
        LaunchedEffect(stopNumber) {
            isLoading = true
            etas = getETA(stopNumber - 1)
            isLoading = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .animateContentSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$stopNumber",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.width(32.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stop.nameC ?: stop.nameE ?: "",
                    style = MaterialTheme.typography.bodyLarge
                )
                if (fare.isNotEmpty()) {
                    Text(
                        text = fare,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(8.dp))
            if (isLoading) {
                Text("Loading ETA...", style = MaterialTheme.typography.bodySmall)
            } else if (etas.isEmpty()) {
                Text("No scheduled departures", style = MaterialTheme.typography.bodySmall)
            } else {
                etas.take(3).forEach { eta ->
                    ETACard(eta = eta)
                }
            }
        }
    }
}
