package com.example.chargefinder.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import com.example.chargefinder.ui.components.connectorOptions
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chargefinder.ui.components.StationCard
import com.example.chargefinder.ui.components.StationUi

@Composable
fun HomeScreen(
    stations: List<StationUi>,
    onOpenMap: () -> Unit,
    onStationClick: (Long) -> Unit,
    onRefresh: () -> Unit,
    vehicle: Set<String>,
    onVehicleChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { HeroCard(stations.size, onOpenMap, onRefresh) }
        item { VehicleSelector(vehicle, onVehicleChange) }
        item { Text("İstasyonlar", style = MaterialTheme.typography.titleLarge) }
        if (stations.isEmpty()) {
            item { Text("Henüz istasyon yok") }
        }
        items(stations, key = { it.id }) { station ->
            StationCard(station = station, onClick = { onStationClick(station.id) })
        }
    }
}

@Composable
private fun HeroCard(stationCount: Int, onOpenMap: () -> Unit, onRefresh: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "ChargeFinder",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text("Yakınındaki şarj istasyonlarını bul")
            Text("$stationCount istasyon listeleniyor", style = MaterialTheme.typography.labelLarge)
            Button(onClick = onOpenMap, modifier = Modifier.fillMaxWidth()) {
                Text("Haritada göster")
            }
            OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
                Text("Konumu ve istasyonları yenile")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehicleSelector(vehicle: Set<String>, onChange: (Set<String>) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Aracımın soket tipleri", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            connectorOptions.forEach { type ->
                FilterChip(
                    selected = type in vehicle,
                    onClick = { onChange(if (type in vehicle) vehicle - type else vehicle + type) },
                    label = { Text(type) }
                )
            }
        }
    }
}
