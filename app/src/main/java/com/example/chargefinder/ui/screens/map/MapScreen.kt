package com.example.chargefinder.ui.screens.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.chargefinder.ui.components.StationCard
import com.example.chargefinder.ui.components.StationUi
import org.osmdroid.config.Configuration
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

/** Draws a round pin with a lightning bolt in the theme color. */
private fun createPin(context: Context, color: Int): Drawable {
    val size = (40 * context.resources.displayMetrics.density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val s = size.toFloat()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    paint.color = color
    val tail = Path().apply {
        moveTo(s * 0.24f, s * 0.58f)
        lineTo(s * 0.5f, s)
        lineTo(s * 0.76f, s * 0.58f)
        close()
    }
    canvas.drawPath(tail, paint)
    canvas.drawCircle(s * 0.5f, s * 0.38f, s * 0.36f, paint)

    paint.color = android.graphics.Color.WHITE
    val bolt = Path().apply {
        moveTo(s * 0.54f, s * 0.14f)
        lineTo(s * 0.34f, s * 0.43f)
        lineTo(s * 0.49f, s * 0.43f)
        lineTo(s * 0.45f, s * 0.63f)
        lineTo(s * 0.66f, s * 0.33f)
        lineTo(s * 0.51f, s * 0.33f)
        close()
    }
    canvas.drawPath(bolt, paint)
    return BitmapDrawable(context.resources, bitmap)
}

/** Blue dot with a white border for the user's own position. */
private fun createUserDot(context: Context): Drawable {
    val size = (22 * context.resources.displayMetrics.density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val half = size / 2f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(half, half, half, paint)
    paint.color = android.graphics.Color.rgb(26, 115, 232)
    canvas.drawCircle(half, half, half * 0.7f, paint)
    return BitmapDrawable(context.resources, bitmap)
}

@Composable
fun MapScreen(
    stations: List<StationUi>,
    userLocation: Pair<Double, Double>?,
    onStationClick: (Long) -> Unit
) {
    val context = LocalContext.current
    val mapView = remember { createMapView(context) }
    val pinColor = MaterialTheme.colorScheme.primary.toArgb()
    val pin = remember(pinColor) { createPin(context, pinColor) }
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    val userDot = remember { createUserDot(context) }
    val userPoint = userLocation?.let { GeoPoint(it.first, it.second) }

    // Open on the user and follow only when the location itself changes.
    LaunchedEffect(userLocation) {
        userPoint?.let {
            mapView.controller.setZoom(14.0)
            mapView.controller.setCenter(it)
        }
    }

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
                    marker.icon = pin
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    marker.setOnMarkerClickListener { _, _ ->
                        selectedId = station.id
                        true
                    }
                    map.overlays.add(marker)
                }
                userPoint?.let { point ->
                    val me = Marker(map)
                    me.position = point
                    me.icon = userDot
                    me.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    me.setOnMarkerClickListener { _, _ -> true }
                    map.overlays.add(me)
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

        if (userPoint != null) {
            SmallFloatingActionButton(
                onClick = {
                    mapView.controller.setZoom(15.0)
                    mapView.controller.animateTo(userPoint)
                },
                modifier = Modifier.align(Alignment.TopStart).padding(top = 72.dp, start = 12.dp)
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = "Konumuma dön")
            }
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
