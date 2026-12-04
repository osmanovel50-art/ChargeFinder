package com.example.chargefinder.data.local

import android.content.Context
import com.example.chargefinder.data.model.ChargingStation
import com.google.gson.Gson

data class CachedStations(
    val latitude: Double,
    val longitude: Double,
    val savedAt: Long,
    val stations: List<ChargingStation>
)

/** Keeps the last successful API result to spare the free Overpass server. */
class StationCache(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("station_cache", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): CachedStations? = runCatching {
        prefs.getString("last", null)?.let { gson.fromJson(it, CachedStations::class.java) }
    }.getOrNull()

    fun save(value: CachedStations) {
        prefs.edit().putString("last", gson.toJson(value)).apply()
    }
}
