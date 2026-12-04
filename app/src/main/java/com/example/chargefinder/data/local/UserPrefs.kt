package com.example.chargefinder.data.local

import android.content.Context
import com.example.chargefinder.ui.components.StationUi
import com.google.gson.Gson

/** Favorites and the user's vehicle connectors, kept between app launches. */
class UserPrefs(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadFavorites(): List<StationUi> = runCatching {
        val json = prefs.getString("favorites", null) ?: return emptyList()
        gson.fromJson(json, Array<StationUi>::class.java).toList()
    }.getOrDefault(emptyList())

    fun saveFavorites(stations: List<StationUi>) {
        prefs.edit().putString("favorites", gson.toJson(stations)).apply()
    }

    fun loadVehicleConnectors(): Set<String> =
        prefs.getStringSet("vehicle", emptySet()).orEmpty().toSet()

    fun saveVehicleConnectors(connectors: Set<String>) {
        prefs.edit().putStringSet("vehicle", connectors).apply()
    }
}
