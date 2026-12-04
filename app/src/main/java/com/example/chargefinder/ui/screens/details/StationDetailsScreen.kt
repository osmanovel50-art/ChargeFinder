package com.example.chargefinder.ui.screens.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chargefinder.ui.components.StationUi
import com.example.chargefinder.ui.components.UNKNOWN
import com.example.chargefinder.ui.components.AvailabilityLabel
import com.example.chargefinder.ui.components.BoltBadge
import com.example.chargefinder.ui.components.LocalVehicleConnectors
import com.example.chargefinder.ui.components.compatibilityText
import com.example.chargefinder.ui.components.connectorsText
import com.example.chargefinder.ui.components.distanceText
import com.example.chargefinder.ui.components.powerText

@Composable
fun StationDetailsScreen(
    station: StationUi,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
        }
        BoltBadge()
        Text(
            station.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        AvailabilityLabel(station)
        compatibilityText(station, LocalVehicleConnectors.current)?.let {
            Text(it, style = MaterialTheme.typography.titleMedium)
        }
        InfoCard {
            Info("Adres", station.address)
            Info("Mesafe (kuş uçuşu)", station.distanceText)
        }
        InfoCard {
            Info("Soket tipleri", station.connectorsText)
            Info("Güç", station.powerText)
            Info("Şarj noktası sayısı", station.numberOfPoints?.toString() ?: UNKNOWN)
        }
        InfoCard {
            Info("Operatör", station.operatorName ?: UNKNOWN)
            Info("Ücret", station.usageCost ?: UNKNOWN)
        }

        Button(
            onClick = { openDirections(context, station) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Yol tarifi al") }

        OutlinedButton(onClick = onToggleFavorite, modifier = Modifier.fillMaxWidth()) {
            Icon(
                if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle")
        }
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) { content() }
    }
}

@Composable
private fun Info(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
