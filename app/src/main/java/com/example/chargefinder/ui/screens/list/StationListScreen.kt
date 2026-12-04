package com.example.chargefinder.ui.screens.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chargefinder.ui.components.StationCard
import com.example.chargefinder.ui.components.StationUi

@Composable
fun StationListScreen(
    stations: List<StationUi>,
    onOpenFilters: () -> Unit,
    onStationClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedButton(onClick = onOpenFilters, modifier = Modifier.fillMaxWidth()) {
                Text("Filtrele ve sırala")
            }
        }
        if (stations.isEmpty()) {
            item { Text("Filtrelere uygun istasyon yok") }
        }
        items(stations, key = { it.id }) { station ->
            StationCard(station = station, onClick = { onStationClick(station.id) })
        }
    }
}
