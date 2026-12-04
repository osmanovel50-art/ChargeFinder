package com.example.chargefinder.ui.screens.details

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.chargefinder.ui.components.StationUi

/** Opens the station in a maps app, or in the browser if there is none. */
fun openDirections(context: Context, station: StationUi) {
    val point = "${station.latitude},${station.longitude}"
    val geo = Uri.parse("geo:$point?q=$point(${Uri.encode(station.name)})")
    val web = Uri.parse("https://www.openstreetmap.org/directions?to=${Uri.encode(point)}")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, geo))
    } catch (e: ActivityNotFoundException) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, web))
        } catch (e2: ActivityNotFoundException) {
            Toast.makeText(context, "Harita uygulaması bulunamadı", Toast.LENGTH_SHORT).show()
        }
    }
}
