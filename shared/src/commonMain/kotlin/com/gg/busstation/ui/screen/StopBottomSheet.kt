package com.gg.busstation.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gg.busstation.data.model.ListItemData
import com.gg.busstation.ui.component.StopItem
import com.gg.busstation.viewmodel.StopUiState
import com.gg.busstation.viewmodel.StopViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Suppress("LocalVariableName")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopBottomSheet(
    item: ListItemData,
    onDismiss: () -> Unit
) {
    val viewModel: StopViewModel = koinViewModel(
        parameters = {
            parametersOf(item.routeId, item.routeSeq, item.co ?: "")
        }
    )
    val _uiState by viewModel.uiState.collectAsState()
    val uiState = _uiState

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.stopNumber ?: "",
                    fontSize = 57.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(end = 10.dp)
                )
                Column {
                    Text(
                        text = item.headline ?: "",
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.tips ?: "",
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(27.dp))
            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp)
            )
            Spacer(modifier = Modifier.height(27.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                    .weight(1f, fill = false),
                colors = CardDefaults.outlinedCardColors(),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    when (val state = uiState) {
                        is StopUiState.Loading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        is StopUiState.Success -> {
                            LazyColumn {
                                itemsIndexed(
                                    state.stops,
                                    key = { index, stop -> "${stop.id}_$index" }
                                ) { index, stop ->
                                    StopItem(
                                        stop = stop,
                                        stopNumber = index + 1,
                                        fare = state.fares.getOrNull(index) ?: "",
                                        companyCode = item.co ?: "",
                                        routeId = item.routeId,
                                        routeSeq = item.routeSeq,
                                        getETA = { stopSeq ->
                                            viewModel.getETA(stopSeq)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
