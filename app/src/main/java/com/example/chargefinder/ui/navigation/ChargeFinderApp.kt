package com.example.chargefinder.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chargefinder.ui.components.EmptyView
import com.example.chargefinder.ui.components.StationsContent
import com.example.chargefinder.ui.components.StationsUiState
import com.example.chargefinder.data.local.UserPrefs
import com.example.chargefinder.ui.components.LocalVehicleConnectors
import com.example.chargefinder.ui.screens.compare.CompareScreen
import com.example.chargefinder.ui.screens.details.StationDetailsScreen
import com.example.chargefinder.ui.screens.favorites.FavoritesScreen
import com.example.chargefinder.ui.screens.filter.FilterScreen
import com.example.chargefinder.ui.screens.filter.StationFilter
import com.example.chargefinder.ui.screens.home.HomeScreen
import com.example.chargefinder.ui.screens.list.StationListScreen
import com.example.chargefinder.ui.screens.map.MapScreen

@Composable
fun ChargeFinderApp(
    uiState: StationsUiState,
    userLocation: Pair<Double, Double>?,
    onRetry: () -> Unit,
    onRefresh: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val stations = (uiState as? StationsUiState.Success)?.stations.orEmpty()

    val context = LocalContext.current
    val prefs = remember { UserPrefs(context) }
    var favorites by remember { mutableStateOf(prefs.loadFavorites()) }
    var vehicle by remember { mutableStateOf(prefs.loadVehicleConnectors()) }
    var compareIds by rememberSaveable { mutableStateOf(arrayListOf<Long>()) }
    var connectors by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var minPowerKw by rememberSaveable { mutableStateOf(0) }
    var maxDistanceKm by rememberSaveable { mutableStateOf(0) }
    var sortByDistance by rememberSaveable { mutableStateOf(true) }

    // Fresh data where available; saved favorites outside the area have no distance.
    val favoriteStations = favorites.map { saved ->
        stations.firstOrNull { it.id == saved.id } ?: saved.copy(distanceKm = null)
    }
    val toggleCompare: (Long) -> Unit = { id ->
        compareIds = ArrayList(
            when {
                id in compareIds -> compareIds - id
                compareIds.size < 3 -> compareIds + id
                else -> compareIds
            }
        )
    }

    val filter = StationFilter(connectors.toSet(), minPowerKw, sortByDistance, maxDistanceKm)
    val filtered = filter.apply(stations)
    val openDetails: (Long) -> Unit = { navController.navigate(detailsRoute(it)) }

    CompositionLocalProvider(LocalVehicleConnectors provides vehicle) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = { navController.openTab(screen) },
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
        (uiState as? StationsUiState.Success)?.notice?.let {
            Text(it, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.labelLarge)
        }
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.weight(1f)
        ) {
            composable(Screen.Home.route) {
                StationsContent(uiState, onRetry) { all ->
                    HomeScreen(
                        stations = all,
                        onOpenMap = { navController.openTab(Screen.Map) },
                        onStationClick = openDetails,
                        onRefresh = onRefresh,
                        vehicle = vehicle,
                        onVehicleChange = {
                            vehicle = it
                            prefs.saveVehicleConnectors(it)
                        }
                    )
                }
            }
            composable(Screen.Map.route) {
                StationsContent(uiState, onRetry) {
                    MapScreen(
                        stations = filtered,
                        userLocation = userLocation,
                        onStationClick = openDetails
                    )
                }
            }
            composable(Screen.StationList.route) {
                StationsContent(uiState, onRetry) {
                    StationListScreen(
                        stations = filtered,
                        onOpenFilters = { navController.navigate(FILTER_ROUTE) },
                        onStationClick = openDetails,
                        compareIds = compareIds,
                        onToggleCompare = toggleCompare,
                        onOpenCompare = { navController.navigate(COMPARE_ROUTE) }
                    )
                }
            }
            composable(Screen.Favorites.route) {
                // Saved favorites stay visible even without a connection.
                FavoritesScreen(stations = favoriteStations, onStationClick = openDetails)
            }
            composable(COMPARE_ROUTE) {
                CompareScreen(
                    stations = compareIds.mapNotNull { id -> stations.firstOrNull { it.id == id } },
                    onRemove = toggleCompare,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(FILTER_ROUTE) {
                FilterScreen(
                    filter = filter,
                    onFilterChange = {
                        connectors = ArrayList(it.connectors)
                        minPowerKw = it.minPowerKw
                        sortByDistance = it.sortByDistance
                        maxDistanceKm = it.maxDistanceKm
                    },
                    onDone = { navController.popBackStack() }
                )
            }
            composable(
                DETAILS_ROUTE,
                arguments = listOf(navArgument("stationId") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("stationId")
                val station = stations.firstOrNull { it.id == id }
                    ?: favoriteStations.firstOrNull { it.id == id }
                if (station == null) {
                    EmptyView("İstasyon bulunamadı")
                } else {
                    StationDetailsScreen(
                        station = station,
                        isFavorite = favorites.any { it.id == station.id },
                        onToggleFavorite = {
                            favorites = if (favorites.any { it.id == station.id }) {
                                favorites.filterNot { it.id == station.id }
                            } else {
                                favorites + station
                            }
                            prefs.saveFavorites(favorites)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
        }
    }
    }
}

private fun NavHostController.openTab(screen: Screen) {
    navigate(screen.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
