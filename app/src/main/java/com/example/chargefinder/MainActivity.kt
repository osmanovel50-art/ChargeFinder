
package com.example.chargefinder

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chargefinder.ui.theme.ChargeFinderTheme
import com.example.chargefinder.ui.navigation.ChargeFinderApp
import com.example.chargefinder.viewmodel.ChargingStationViewModel

class MainActivity : ComponentActivity() {

    private fun hasLocationPermission(): Boolean {

        val fine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fine || coarse
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            ChargeFinderTheme {

                val stationViewModel: ChargingStationViewModel =
                    viewModel()

                val uiState by stationViewModel.uiState
                    .collectAsStateWithLifecycle()

                var initialized by rememberSaveable {
                    mutableStateOf(false)
                }

                val permissionLauncher =
                    rememberLauncherForActivityResult(
                        contract = ActivityResultContracts
                            .RequestMultiplePermissions()
                    ) {
                        stationViewModel.loadNearbyStations()
                    }

                val requestLocation = {

                    if (hasLocationPermission()) {

                        stationViewModel.loadNearbyStations()

                    } else {

                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }

                LaunchedEffect(Unit) {

                    if (!initialized) {
                        initialized = true
                        requestLocation()
                    }
                }

                ChargeFinderApp(
                    uiState = uiState,
                    onRetry = {
                        requestLocation()
                    }
                )
            }
        }
    }
}
