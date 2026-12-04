package com.example.chargefinder.ui.components

import androidx.compose.runtime.compositionLocalOf

val connectorOptions =
    listOf("Type 2", "CCS2", "CHAdeMO", "Type 1", "CCS1", "Schuko", "NACS")

/** Connector types of the user's vehicle; empty when not chosen. */
val LocalVehicleConnectors = compositionLocalOf { emptySet<String>() }

/** Null when the vehicle is not chosen. */
fun compatibilityText(station: StationUi, vehicle: Set<String>): String? = when {
    vehicle.isEmpty() -> null
    station.connectorTypes.isEmpty() -> "Araç uyumu: $UNKNOWN"
    station.connectorTypes.any { it in vehicle } -> "Aracınla uyumlu"
    else -> "Kayıtlı soketler aracına uymuyor"
}
