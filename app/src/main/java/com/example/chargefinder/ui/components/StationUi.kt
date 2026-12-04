package com.example.chargefinder.ui.components

/** What the UI needs to draw a station. Real data models will be mapped to this. */
data class StationUi(
    val id: String,
    val name: String,
    val address: String,
    val connector: String,
    val powerKw: Int,
    val isAvailable: Boolean,
    val distanceKm: Double? = null
)

/** Temporary test data, to be removed once real data is connected. */
val sampleStations = listOf(
    StationUi("1", "Test İstasyonu A", "Kadıköy, İstanbul", "CCS2", 120, true, 1.2),
    StationUi("2", "Test İstasyonu B", "Beşiktaş, İstanbul", "Type 2", 22, false, 3.4),
    StationUi("3", "Test İstasyonu C", "Şişli, İstanbul", "CHAdeMO", 50, true)
)
