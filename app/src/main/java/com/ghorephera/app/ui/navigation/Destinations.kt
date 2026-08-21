package com.ghorephera.app.ui.navigation

sealed class Destinations(val route: String, val label: String) {
    data object Countdown : Destinations("countdown", "Countdown")
    data object Flights : Destinations("flights", "Flights")
    data object Gifts : Destinations("gifts", "Gifts")
    data object Souvenirs : Destinations("souvenirs", "Souvenirs")
    data object Settings : Destinations("settings", "Settings")

    companion object {
        val bottomBar = listOf(Countdown, Flights, Gifts, Souvenirs)
    }
}
