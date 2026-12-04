package com.example.chargefinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StationCard(
    station: StationUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(station.name, style = MaterialTheme.typography.titleMedium)
            Text(station.address, style = MaterialTheme.typography.bodyMedium)
            val distance = station.distanceKm?.let { " • $it km" }.orEmpty()
            Text(
                "${station.connector} • ${station.powerKw} kW$distance",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                if (station.isAvailable) "Müsait" else "Dolu",
                color = if (station.isAvailable) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
