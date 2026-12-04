package com.example.chargefinder.ui.screens.filter

import com.example.chargefinder.ui.components.StationUi

data class StationFilter(
    val connectors: Set<String> = emptySet(),
    val minPowerKw: Int = 0,
    val sortByDistance: Boolean = true
) {
    /** Stations with unknown data are hidden only when that filter is active. */
    fun apply(stations: List<StationUi>): List<StationUi> {
        val filtered = stations.filter { station ->
            (connectors.isEmpty() || station.connectorTypes.any { it in connectors }) &&
                (minPowerKw == 0 || (station.powerKw ?: 0.0) >= minPowerKw)
        }
        return if (sortByDistance) {
            filtered.sortedBy { it.distanceKm ?: Double.MAX_VALUE }
        } else {
            filtered.sortedBy { it.name.lowercase() }
        }
    }
}
