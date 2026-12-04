package com.example.chargefinder.ui.screens.filter

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val connectorOptions =
    listOf("Type 2", "CCS2", "CHAdeMO", "Type 1", "CCS1", "Schuko", "NACS")
private val powerOptions = listOf(0, 22, 50, 100, 150)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    filter: StationFilter,
    onFilterChange: (StationFilter) -> Unit,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Filtreler", style = MaterialTheme.typography.headlineSmall)

        Text("Soket tipi", style = MaterialTheme.typography.titleMedium)
        ChipRow {
            connectorOptions.forEach { type ->
                val selected = type in filter.connectors
                FilterChip(
                    selected = selected,
                    onClick = {
                        val connectors =
                            if (selected) filter.connectors - type else filter.connectors + type
                        onFilterChange(filter.copy(connectors = connectors))
                    },
                    label = { Text(type) }
                )
            }
        }

        Text("En az güç", style = MaterialTheme.typography.titleMedium)
        ChipRow {
            powerOptions.forEach { power ->
                FilterChip(
                    selected = filter.minPowerKw == power,
                    onClick = { onFilterChange(filter.copy(minPowerKw = power)) },
                    label = { Text(if (power == 0) "Tümü" else "$power+ kW") }
                )
            }
        }

        Text("Sıralama", style = MaterialTheme.typography.titleMedium)
        ChipRow {
            FilterChip(
                selected = filter.sortByDistance,
                onClick = { onFilterChange(filter.copy(sortByDistance = true)) },
                label = { Text("Mesafe") }
            )
            FilterChip(
                selected = !filter.sortByDistance,
                onClick = { onFilterChange(filter.copy(sortByDistance = false)) },
                label = { Text("İsim") }
            )
        }

        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Uygula") }
        TextButton(onClick = { onFilterChange(StationFilter()) }) { Text("Temizle") }
    }
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) { content() }
}
