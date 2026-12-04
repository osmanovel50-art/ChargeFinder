
package com.example.chargefinder.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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

    fun loadNearbyStations() {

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

                val stations = repository.getNearbyStations(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    radiusMeters = 10000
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
}
