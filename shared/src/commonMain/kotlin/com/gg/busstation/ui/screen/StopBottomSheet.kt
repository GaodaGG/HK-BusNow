package com.gg.busstation.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = item.stopNumber ?: "",
                style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.headline ?: "",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))

            when (val state = uiState) {
                is StopUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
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
