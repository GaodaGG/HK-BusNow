package com.gg.busstation.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.gg.busstation.data.model.ListItemData
import org.jetbrains.compose.resources.painterResource

@Composable
fun BusRouteItem(
    item: ListItemData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPin: (() -> Unit)? = null,
    onUnpin: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.stopNumber ?: "",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.headline ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!item.tips.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.tips,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (onPin != null || onUnpin != null || onDelete != null) {
            IconButton(onClick = { expanded = true }) {
                Text("More")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                onPin?.let {
                    DropdownMenuItem(
                        text = { Text("Pin") },
                        onClick = { expanded = false; it() }
                    )
                }
                onUnpin?.let {
                    DropdownMenuItem(
                        text = { Text("Unpin") },
                        onClick = { expanded = false; it() }
                    )
                }
                onDelete?.let {
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = { expanded = false; it() }
                    )
                }
            }
        }
    }
}
