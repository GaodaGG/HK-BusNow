package com.gg.busstation.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gg.busstation.ui.component.BusRouteItem
import com.gg.busstation.viewmodel.HomeUiState
import com.gg.busstation.viewmodel.HomeViewModel
import org.koin.compose.viewmodel.koinViewModel

@Suppress("LocalVariableName")
@Composable
fun HomeScreen(
    onItemClick: (com.gg.busstation.data.model.ListItemData) -> Unit
) {
    val viewModel: HomeViewModel = koinViewModel()
    val _uiState by viewModel.uiState.collectAsState()
    val uiState = _uiState

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when (val state = uiState) {
            is HomeUiState.Loading -> {
                // Old XML had no loading indicator; show nothing while loading
            }

            is HomeUiState.Empty -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // TODO: error_48px icon
                        Text(
                            text = "Search and Click a route to save it here",
                            fontSize = 16.sp,
                            modifier = Modifier.padding(bottom = 90.dp)
                        )
                    }
                }
            }

            is HomeUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.items, key = { "${it.routeId}_${it.routeSeq}" }) { item ->
                        BusRouteItem(
                            item = item,
                            onClick = { onItemClick(item) },
                            onPin = { viewModel.pin(item.routeId, item.routeSeq) },
                            onUnpin = { viewModel.unpin(item.routeId, item.routeSeq) },
                            onDelete = { viewModel.delete(item.routeId, item.routeSeq) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
