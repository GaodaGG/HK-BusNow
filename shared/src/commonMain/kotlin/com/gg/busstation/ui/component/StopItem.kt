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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.sp
import com.gg.busstation.data.model.ETA
import com.gg.busstation.data.model.Stop
import com.gg.busstation.util.parseEtaMinutes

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
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$stopNumber",
                fontSize = 22.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                modifier = Modifier.width(55.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stop.nameC ?: stop.nameE ?: "",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (fare.isNotEmpty()) {
                    Text(
                        text = fare,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 43.5.dp, bottom = 16.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else if (etas.isEmpty()) {
                    Text(
                        text = "已无预定班次",
                        fontSize = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(88.dp)
                            .padding(vertical = 16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    etas.take(3).forEach { eta ->
                        val minutes = parseEtaMinutes(eta.time).toInt()
                        val rmk = eta.getRmk("zh")
                        val co = eta.co ?: ""
                        ETACard(
                            minutes = minutes,
                            rmk = rmk,
                            co = co,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
