
package com.example.chargefinder.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chargefinder.data.local.CachedStations
import com.example.chargefinder.data.local.StationCache
import com.example.chargefinder.data.repository.ChargingStationRepository
import com.example.chargefinder.location.LocationManager
import com.example.chargefinder.ui.components.StationsUiState
import com.example.chargefinder.ui.components.toUi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ChargingStationViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = ChargingStationRepository()

    private val locationManager =
        LocationManager(application)

    private val _uiState =
        MutableStateFlow<StationsUiState>(
            StationsUiState.Loading
        )

    val uiState: StateFlow<StationsUiState> =
        _uiState.asStateFlow()

    private val _userLocation =
        MutableStateFlow<Location?>(null)

    val userLocation: StateFlow<Location?> =
        _userLocation.asStateFlow()

    private var loadingJob: Job? = null

    private val cache = StationCache(application)

    /** True after the first load request; survives rotation with the ViewModel. */
    var started = false

    fun loadNearbyStations(forceRefresh: Boolean = false) {

        started = true

        loadingJob?.cancel()

        loadingJob = viewModelScope.launch {

            _uiState.value = StationsUiState.Loading

            try {

                if (!locationManager.hasLocationPermission()) {

                    _uiState.value = StationsUiState.Error(
                        "Konum izni verilmedi."
                    )

                    return@launch
                }

                val location =
                    locationManager.getCurrentLocation()

                if (location == null) {

                    _uiState.value = StationsUiState.Error(
                        "Konum alınamadı. GPS ayarlarını kontrol edin."
                    )

                    return@launch
                }

                _userLocation.value = location

                val cached = cache.load()
                val now = System.currentTimeMillis()

                // Recent data for almost the same place: no new request.
                if (!forceRefresh && cached != null &&
                    now - cached.savedAt < 10 * 60 * 1000L &&
                    metersFrom(location, cached) < 500
                ) {
                    _uiState.value = cachedState(location, cached, null)
                    return@launch
                }

                val stations = try {
                    repository.getNearbyStations(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        radiusMeters = 10000
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Server busy or offline: show saved data from nearby, up to a day old.
                    if (cached != null &&
                        now - cached.savedAt < 24 * 60 * 60 * 1000L &&
                        metersFrom(location, cached) < 3000
                    ) {
                        _uiState.value = cachedState(
                            location, cached,
                            "Sunucuya ulaşılamadı, kayıtlı veriler gösteriliyor."
                        )
                        return@launch
                    }
                    throw e
                }

                cache.save(
                    CachedStations(location.latitude, location.longitude, now, stations)
                )

                val uiStations = stations.map { station ->
                    station.toUi()
                }

                _uiState.value =
                    StationsUiState.Success(uiStations)

            } catch (e: CancellationException) {

                throw e

            } catch (e: SecurityException) {

                _uiState.value = StationsUiState.Error(
                    "Konum erişim izni bulunamadı."
                )

            } catch (e: HttpException) {

                val message = when (e.code()) {

                    429 -> "Çok fazla istek gönderildi. Biraz sonra tekrar deneyin."

                    502, 503, 504 ->
                        "API sunucusu şu anda yoğun veya erişilemiyor. Tekrar deneyin."

                    else ->
                        "Sunucu bağlantı hatası: ${e.code()}"
                }

                _uiState.value =
                    StationsUiState.Error(message)

            } catch (e: IOException) {

                _uiState.value = StationsUiState.Error(
                    "İnternet bağlantısını veya sunucu erişimini kontrol edin."
                )

            } catch (e: Exception) {

                _uiState.value = StationsUiState.Error(
                    "İstasyonlar yüklenirken bir hata oluştu."
                )
            }
        }
    }

    fun retry() {
        loadNearbyStations()
    }

    private fun metersFrom(location: Location, cached: CachedStations): Float {
        val result = FloatArray(1)
        Location.distanceBetween(
            location.latitude, location.longitude,
            cached.latitude, cached.longitude, result
        )
        return result[0]
    }

    /** Distances are recalculated from the current position. */
    private fun cachedState(
        location: Location,
        cached: CachedStations,
        notice: String?
    ): StationsUiState.Success {
        val stations = cached.stations.map { station ->
            val result = FloatArray(1)
            Location.distanceBetween(
                location.latitude, location.longitude,
                station.latitude, station.longitude, result
            )
            station.copy(distanceKm = result[0] / 1000.0).toUi()
        }.sortedBy { it.distanceKm }
        return StationsUiState.Success(stations, notice)
    }
}
