package com.example.chargefinder.ui.screens.map

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.chargefinder.ui.components.StationCard
import com.example.chargefinder.ui.components.StationUi
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private const val USER_AGENT = "ChargeFinder/1.0 (github.com/osmanovel50-art/ChargeFinder)"

private fun createMapView(context: Context): MapView {
    Configuration.getInstance().load(
        context,
        context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
    )
    // OpenStreetMap tile servers require an identifying user agent.
    Configuration.getInstance().userAgentValue = USER_AGENT
    Configuration.getInstance().additionalHttpRequestProperties["Referer"] =
        "https://github.com/osmanovel50-art/ChargeFinder"
    return MapView(context).apply {
        setTileSource(
            org.osmdroid.tileprovider.tilesource.XYTileSource(
                "OsmHot", 0, 19, 256, ".png",
                arrayOf(
                    "https://a.tile.openstreetmap.fr/hot/",
                    "https://b.tile.openstreetmap.fr/hot/"
                )
            )
        )
        setMultiTouchControls(true)
        controller.setZoom(13.0)
        controller.setCenter(GeoPoint(39.9208, 32.8541)) // Ankara
    }
}

@Composable
fun MapScreen(stations: List<StationUi>, onStationClick: (Long) -> Unit) {
    val context = LocalContext.current
    val mapView = remember { createMapView(context) }
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    // Center only when the station list changes, not after every tap.
    val centeredOn = remember { mutableListOf<Long>() }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize().clipToBounds(),
            update = { map ->
                map.overlays.clear()
                stations.forEach { station ->
                    val marker = Marker(map)
                    marker.position = GeoPoint(station.latitude, station.longitude)
                    marker.title = station.name
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    marker.setOnMarkerClickListener { _, _ ->
                        selectedId = station.id
                        true
                    }
                    map.overlays.add(marker)
                }
                val ids = stations.map { it.id }
                if (ids != centeredOn) {
                    stations.firstOrNull()?.let {
                        map.controller.setCenter(GeoPoint(it.latitude, it.longitude))
                    }
                    centeredOn.clear()
                    centeredOn.addAll(ids)
                }
                map.invalidate()
            }
        )

        Surface(modifier = Modifier.align(Alignment.TopEnd)) {
            Text(
                "© OpenStreetMap katkıcıları",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(4.dp)
            )
        }

        stations.firstOrNull { it.id == selectedId }?.let { station ->
            StationCard(
                station = station,
                onClick = { onStationClick(station.id) },
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
            )
        }
    }
}
