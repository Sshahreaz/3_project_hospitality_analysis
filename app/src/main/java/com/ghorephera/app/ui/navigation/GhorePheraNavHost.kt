package com.ghorephera.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ghorephera.app.ui.components.ComingSoonScreen
import com.ghorephera.app.ui.components.GpBottomBar
import com.ghorephera.app.ui.countdown.CountdownScreen
import com.ghorephera.app.ui.settings.SettingsScreen

@Composable
fun GhorePheraNavHost() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBottomBar = route in Destinations.bottomBar.map { it.route }

    Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        NavHost(
            navController = navController,
            startDestination = Destinations.Countdown.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Destinations.Countdown.route) {
                CountdownScreen(
                    onOpenSettings = { navController.navigate(Destinations.Settings.route) },
                    onOpenFlights = {
                        navController.navigate(Destinations.Flights.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Destinations.Flights.route) {
                ComingSoonScreen("Flights", "Coming next — seeded offers ready in Room.")
            }
            composable(Destinations.Gifts.route) {
                ComingSoonScreen("Gifts", "Coming next — Amma, Abba, Nusrat & Rafi seeded.")
            }
            composable(Destinations.Souvenirs.route) {
                ComingSoonScreen("Souvenirs", "Coming next — weight tracked against 46kg.")
            }
            composable(Destinations.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
        }

        if (showBottomBar) {
            GpBottomBar(
                currentRoute = route,
                onNavigate = { dest ->
                    navController.navigate(dest.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
