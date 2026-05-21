package com.gg.busstation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val rows = listOf(
    listOf("1", "2", "3", "A", "B", "C"),
    listOf("4", "5", "6", "D", "E", "F"),
    listOf("7", "8", "9", "G", "H", "J"),
    listOf("K", "L", "M", "N", "P", "R"),
    listOf("S", "T", "U", "V", "W", "Y"),
    listOf("X", "backspace", "delete")
)

@Composable
fun SearchKeyboard(
    onKeyClick: (String) -> Unit,
    currentText: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rowKeys.forEach { key ->
                    val label = when (key) {
                        "backspace" -> "<"
                        "delete" -> "X"
                        else -> key
                    }
                    OutlinedButton(
                        onClick = {
                            val newText = when (key) {
                                "delete" -> ""
                                "backspace" -> currentText.dropLast(1)
                                else -> currentText + key
                            }
                            onKeyClick(newText)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(2.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
