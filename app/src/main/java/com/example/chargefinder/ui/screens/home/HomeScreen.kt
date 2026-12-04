package com.example.chargefinder.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.chargefinder.ui.components.StationCard
import com.example.chargefinder.ui.components.StationUi
import com.example.chargefinder.ui.components.sampleStations
import com.example.chargefinder.ui.theme.ChargeFinderTheme

@Composable
fun HomeScreen(
    stations: List<StationUi>,
    onOpenMap: () -> Unit,
    onStationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("ChargeFinder", style = MaterialTheme.typography.headlineMedium)
            Text("Yakınındaki şarj istasyonlarını bul")
        }
        item {
            Button(onClick = onOpenMap, modifier = Modifier.fillMaxWidth()) {
                Text("Haritada göster")
            }
        }
        item { Text("İstasyonlar", style = MaterialTheme.typography.titleLarge) }
        if (stations.isEmpty()) {
            item { Text("Henüz istasyon yok") }
        }
        items(stations, key = { it.id }) { station ->
            StationCard(station = station, onClick = { onStationClick(station.id) })
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    ChargeFinderTheme {
        HomeScreen(sampleStations, onOpenMap = {}, onStationClick = {})
    }
}
