package com.example.chargefinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) { content() }
}

@Composable
fun EmptyView(message: String) {
    Centered { Text(message, textAlign = TextAlign.Center) }
}

/** Shows loading, error or empty state; calls content only when there are stations. */
@Composable
fun StationsContent(
    state: StationsUiState,
    onRetry: () -> Unit,
    content: @Composable (List<StationUi>) -> Unit
) {
    when (state) {
        StationsUiState.Loading -> Centered {
            CircularProgressIndicator()
            Text("İstasyonlar yükleniyor…")
        }
        is StationsUiState.Error -> Centered {
            Text(state.message, textAlign = TextAlign.Center)
            Button(onClick = onRetry) { Text("Tekrar dene") }
        }
        is StationsUiState.Success ->
            if (state.stations.isEmpty()) {
                EmptyView("Yakında istasyon bulunamadı")
            } else {
                content(state.stations)
            }
    }
}
