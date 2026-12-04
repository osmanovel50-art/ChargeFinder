package com.example.chargefinder.ui.components

/** State the ViewModel has to provide to the UI. */
sealed interface StationsUiState {
    data object Loading : StationsUiState
    data class Error(val message: String) : StationsUiState
    data class Success(
        val stations: List<StationUi>,
        /** Shown above the screens, e.g. when saved data is displayed. */
        val notice: String? = null
    ) : StationsUiState
}
