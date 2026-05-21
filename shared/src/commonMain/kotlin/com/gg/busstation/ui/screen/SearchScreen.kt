package com.gg.busstation.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gg.busstation.ui.component.BusRouteItem
import com.gg.busstation.ui.component.SearchKeyboard
import com.gg.busstation.viewmodel.SearchUiState
import com.gg.busstation.viewmodel.SearchViewModel
import org.koin.compose.viewmodel.koinViewModel

@Suppress("LocalVariableName")
@Composable
fun SearchScreen() {
    val viewModel: SearchViewModel = koinViewModel()
    val _uiState by viewModel.uiState.collectAsState()
    val uiState = _uiState
    val query by viewModel.query.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            label = { Text("Search route") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        when (uiState) {
            is SearchUiState.Empty -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Enter route number to search")
                }
            }

            is SearchUiState.Results -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(uiState.items, key = { "${it.routeId}_${it.routeSeq}" }) { item ->
                        BusRouteItem(
                            item = item,
                            onClick = { /* TODO: show bottom sheet */ },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        SearchKeyboard(
            onKeyClick = viewModel::onQueryChange,
            currentText = query,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
