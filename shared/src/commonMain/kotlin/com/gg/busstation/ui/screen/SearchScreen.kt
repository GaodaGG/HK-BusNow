package com.gg.busstation.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gg.busstation.ui.component.BusRouteItem
import com.gg.busstation.ui.component.SearchKeyboard
import com.gg.busstation.viewmodel.SearchUiState
import com.gg.busstation.viewmodel.SearchViewModel
import org.koin.compose.viewmodel.koinViewModel

@Suppress("LocalVariableName")
@Composable
fun SearchScreen(
    onItemClick: (com.gg.busstation.data.model.ListItemData) -> Unit
) {
    val viewModel: SearchViewModel = koinViewModel()
    val _uiState by viewModel.uiState.collectAsState()
    val uiState = _uiState
    val query by viewModel.query.collectAsState()
    val validChars by viewModel.validChars.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TextField(
            value = query,
            onValueChange = {},
            readOnly = true,
            label = { Text("Search for a route") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (val state = uiState) {
                is SearchUiState.Empty -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // TODO: error_48px icon
                            Text(
                                text = "Click keyboard to search",
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                is SearchUiState.Results -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.items, key = { "${it.routeId}_${it.routeSeq}" }) { item ->
                            BusRouteItem(
                                item = item,
                                onClick = { onItemClick(item) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        SearchKeyboard(
            onKeyClick = viewModel::onKeyClick,
            currentText = query,
            validChars = validChars,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
