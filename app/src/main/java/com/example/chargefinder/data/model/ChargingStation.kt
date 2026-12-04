package com.example.chargefinder.data.model

data class ChargingStation(
    val id: Long,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double? = null,
    val powerKW: Double? = null,
    val connectorTypes: List<String> = emptyList(),
    val isOperational: Boolean? = null,
    val numberOfPoints: Int? = null,
    val operatorName: String? = null,
    val usageCost: String? = null
)