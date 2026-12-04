package com.example.chargefinder.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chargefinder.ui.components.EmptyView
import com.example.chargefinder.ui.components.StationCard
import com.example.chargefinder.ui.components.StationUi

@Composable
fun FavoritesScreen(stations: List<StationUi>, onStationClick: (Long) -> Unit) {
    if (stations.isEmpty()) {
        EmptyView("Henüz favori istasyon yok")
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(stations, key = { it.id }) { station ->
            StationCard(station = station, onClick = { onStationClick(station.id) })
        }
    }
}
