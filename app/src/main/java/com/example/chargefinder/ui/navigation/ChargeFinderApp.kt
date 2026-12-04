package com.example.chargefinder.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.chargefinder.ui.components.sampleStations
import com.example.chargefinder.ui.screens.PlaceholderScreen
import com.example.chargefinder.ui.screens.home.HomeScreen

@Composable
fun ChargeFinderApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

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
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    stations = sampleStations,
                    onOpenMap = { navController.openTab(Screen.Map) },
                    onStationClick = { navController.navigate(detailsRoute(it)) }
                )
            }
            composable(Screen.Map.route) { PlaceholderScreen(Screen.Map.title) }
            composable(Screen.StationList.route) { PlaceholderScreen(Screen.StationList.title) }
            composable(Screen.Favorites.route) { PlaceholderScreen(Screen.Favorites.title) }
            composable(DETAILS_ROUTE) { PlaceholderScreen("İstasyon detayı") }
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
