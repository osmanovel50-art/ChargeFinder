package com.example.chargefinder.ui.screens.compare

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chargefinder.ui.components.LocalVehicleConnectors
import com.example.chargefinder.ui.components.StationUi
import com.example.chargefinder.ui.components.UNKNOWN
import com.example.chargefinder.ui.components.compatibilityText
import com.example.chargefinder.ui.components.connectorsText
import com.example.chargefinder.ui.components.distanceText
import com.example.chargefinder.ui.components.powerText

@Composable
fun CompareScreen(
    stations: List<StationUi>,
    onRemove: (Long) -> Unit,
    onBack: () -> Unit
) {
    val vehicle = LocalVehicleConnectors.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("Geri") }
        Text("Karşılaştırma", style = MaterialTheme.typography.headlineSmall)
        if (stations.size < 2) {
            Text("Karşılaştırmak için listeden en az 2 istasyon seçin.")
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            stations.forEach { station ->
                Card(modifier = Modifier.width(180.dp)) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(station.name, style = MaterialTheme.typography.titleMedium, minLines = 2, maxLines = 2)
                        Value("Mesafe", station.distanceText)
                        Value("Güç", station.powerText)
                        Value("Soketler", station.connectorsText)
                        Value("Şarj noktası", station.numberOfPoints?.toString() ?: UNKNOWN)
                        Value("Ücret", station.usageCost ?: UNKNOWN)
                        Value("Operatör", station.operatorName ?: UNKNOWN)
                        compatibilityText(station, vehicle)?.let { Value("Araç", it) }
                        TextButton(onClick = { onRemove(station.id) }) { Text("Çıkar") }
                    }
                }
            }
        }
    }
}

@Composable
private fun Value(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
