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
            Text("Soket: ${station.connectorsText}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Güç: ${station.powerText} • Mesafe: ${station.distanceText}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Müsaitlik: ${station.availabilityText}",
                color = when (station.isAvailable) {
                    true -> MaterialTheme.colorScheme.primary
                    false -> MaterialTheme.colorScheme.error
                    null -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
