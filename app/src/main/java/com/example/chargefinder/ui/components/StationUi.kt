package com.example.chargefinder.ui.components

import com.example.chargefinder.data.model.ChargingStation
import java.util.Locale

const val UNKNOWN = "Bilinmiyor"

/** What the UI needs to draw a station. Built from ChargingStation with toUi(). */
data class StationUi(
    val id: Long,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val connectorTypes: List<String> = emptyList(),
    val powerKw: Double? = null,
    val isAvailable: Boolean? = null,
    val distanceKm: Double? = null,
    val numberOfPoints: Int? = null,
    val operatorName: String? = null,
    val usageCost: String? = null
)

fun ChargingStation.toUi() = StationUi(
    id = id,
    name = name,
    address = address,
    latitude = latitude,
    longitude = longitude,
    connectorTypes = connectorTypes,
    powerKw = powerKW,
    // Overpass has no live availability. Only "not operational" can be known.
    isAvailable = if (isOperational == false) false else null,
    distanceKm = distanceKm,
    numberOfPoints = numberOfPoints,
    operatorName = operatorName,
    usageCost = usageCost
)

val StationUi.connectorsText: String
    get() = if (connectorTypes.isEmpty()) UNKNOWN else connectorTypes.joinToString(", ")

val StationUi.powerText: String
    get() = powerKw?.let {
        if (it % 1.0 == 0.0) "${it.toInt()} kW" else "$it kW"
    } ?: UNKNOWN

val StationUi.distanceText: String
    get() = distanceKm?.let { String.format(Locale.US, "%.1f km", it) } ?: UNKNOWN

val StationUi.availabilityText: String
    get() = when (isAvailable) {
        true -> "Müsait"
        false -> "Müsait değil"
        null -> UNKNOWN
    }
