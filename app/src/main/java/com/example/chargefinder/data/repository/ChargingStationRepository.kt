
package com.example.chargefinder.data.repository

import android.util.Log
import com.example.chargefinder.data.model.ChargingStation
import com.example.chargefinder.data.remote.OverpassElement
import com.example.chargefinder.data.remote.OverpassResponse
import com.example.chargefinder.data.remote.RetrofitClient
import kotlinx.coroutines.delay
import retrofit2.HttpException
import java.io.IOException
import kotlin.math.*

class ChargingStationRepository {

    private val api = RetrofitClient.overpassApi

    private suspend fun requestWithRetry(
        query: String
    ): OverpassResponse {

        val maxAttempts = 3
        var waitTime = 5000L

        for (attempt in 1..maxAttempts) {

            try {

                Log.d(
                    "ChargeFinderAPI",
                    "API denemesi: $attempt/$maxAttempts"
                )

                return api.getChargingStations(query)

            } catch (e: HttpException) {

                val retryable = e.code() in listOf(
                    429, 502, 503, 504
                )

                if (!retryable || attempt == maxAttempts) {
                    throw e
                }

                val retryAfter = e.response()
                    ?.headers()
                    ?.get("Retry-After")
                    ?.toLongOrNull()

                val delayMillis = if (retryAfter != null &&
                    retryAfter in 0..60
                ) {
                    maxOf(waitTime, retryAfter * 1000L)
                } else if (retryAfter != null || e.code() == 429) {
                    throw e
                } else {
                    waitTime
                }

                Log.w(
                    "ChargeFinderAPI",
                    "HTTP ${e.code()}. ${delayMillis / 1000} saniye bekleniyor."
                )

                delay(delayMillis)

            } catch (e: IOException) {

                if (attempt == maxAttempts) {
                    throw e
                }

                Log.w(
                    "ChargeFinderAPI",
                    "Baglanti hatasi. Tekrar denenecek."
                )

                delay(waitTime)
            }

            waitTime *= 2
        }

        throw IllegalStateException(
            "API istegi tamamlanamadi."
        )
    }

    suspend fun getNearbyStations(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int = 10000
    ): List<ChargingStation> {

        require(latitude in -90.0..90.0)
        require(longitude in -180.0..180.0)
        require(radiusMeters in 1..50000)

        val query = """
            [out:json][timeout:60];
            nwr["amenity"="charging_station"]
            (around:$radiusMeters,$latitude,$longitude);
            out center;
        """.trimIndent()

        val response = requestWithRetry(query)

        if (!response.remark.isNullOrBlank()) {
            throw IllegalStateException(response.remark)
        }

        val stations = response.elements.orEmpty()
            .mapNotNull { element ->
                mapToStation(element, latitude, longitude)
            }
            .distinctBy { it.id }
            .sortedBy { it.distanceKm }

        Log.d(
            "ChargeFinderAPI",
            "Bulunan istasyon sayisi: ${stations.size}"
        )

        return stations
    }

    private fun mapToStation(
        element: OverpassElement,
        userLat: Double,
        userLon: Double
    ): ChargingStation? {

        val tags = element.tags.orEmpty()

        if (tags["motorcar"] == "no" ||
            tags["note"]?.contains(
                "wheelchair",
                ignoreCase = true
            ) == true
        ) {
            return null
        }

        val lat = element.lat
            ?: element.center?.lat
            ?: return null

        val lon = element.lon
            ?: element.center?.lon
            ?: return null

        val operator = tags["operator"]
            ?: tags["brand"]
            ?: tags["network"]

        val name = tags["name"]
            ?: operator
            ?: "Şarj İstasyonu"

        val address = listOfNotNull(
            tags["addr:street"],
            tags["addr:housenumber"],
            tags["addr:city"],
            tags["addr:province"]
        ).distinct().joinToString(", ")
            .ifBlank { "Adres bilgisi bulunamadı" }

        val connectors = mutableListOf<String>()

        val socketTypes = mapOf(
            "socket:type2" to "Type 2",
            "socket:type2_combo" to "CCS2",
            "socket:chademo" to "CHAdeMO",
            "socket:type1" to "Type 1",
            "socket:type1_combo" to "CCS1",
            "socket:schuko" to "Schuko",
            "socket:nacs" to "NACS"
        )

        socketTypes.forEach { (key, label) ->

            val value = tags[key]

            if (value != null &&
                (value == "yes" ||
                        (value.toIntOrNull() ?: 0) > 0)
            ) {
                connectors.add(label)
            }
        }

        if (tags["socket"] == "type2") {
            connectors.add("Type 2")
        }

        val powerKW = tags.entries
            .filter {
                it.key.startsWith("socket:") &&
                        it.key.endsWith(":output")
            }
            .flatMap { entry ->
                Regex(
                    """(\d+(?:[.,]\d+)?)\s*kW\b""",
                    RegexOption.IGNORE_CASE
                ).findAll(entry.value).mapNotNull {
                    it.groupValues[1]
                        .replace(",", ".")
                        .toDoubleOrNull()
                }.toList()
            }
            .maxOrNull()

        val typeCode = when (element.type) {
            "node" -> 0L
            "way" -> 1L
            "relation" -> 2L
            else -> return null
        }

        val uniqueId = element.id * 3L + typeCode

        return ChargingStation(
            id = uniqueId,
            name = name,
            address = address,
            latitude = lat,
            longitude = lon,
            distanceKm = calculateDistance(
                userLat, userLon, lat, lon
            ),
            powerKW = powerKW,
            connectorTypes = connectors.distinct(),
            isOperational = null,
            numberOfPoints = tags["capacity"]?.toIntOrNull(),
            operatorName = operator,
            usageCost = tags["charge"] ?: when (tags["fee"]) {
                "no" -> "Ücretsiz"
                "yes" -> "Ücretli"
                else -> null
            }
        )
    }

    private fun calculateDistance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {

        val earthRadius = 6371.0

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) *
                cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)

        val safeA = a.coerceIn(0.0, 1.0)

        val c = 2 * atan2(
            sqrt(safeA),
            sqrt(1 - safeA)
        )

        return earthRadius * c
    }
}
