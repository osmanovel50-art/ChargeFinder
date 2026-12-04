package com.example.chargefinder.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.graphics.vector.ImageVector

enum class Screen(val route: String, val title: String, val icon: ImageVector) {
    Home("home", "Ana Sayfa", Icons.Filled.Home),
    Map("map", "Harita", Icons.Filled.LocationOn),
    StationList("stations", "Liste", Icons.AutoMirrored.Filled.List),
    Favorites("favorites", "Favoriler", Icons.Filled.Favorite)
}

const val DETAILS_ROUTE = "details/{stationId}"

const val FILTER_ROUTE = "filters"
const val COMPARE_ROUTE = "compare"

fun detailsRoute(stationId: Long) = "details/$stationId"
