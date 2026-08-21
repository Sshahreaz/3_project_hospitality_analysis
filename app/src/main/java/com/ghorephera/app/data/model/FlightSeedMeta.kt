package com.ghorephera.app.data.model

data class NearbyDate(
    val date: String,
    val priceUsd: Double
)

data class FlightSeedMeta(
    val origin: String,
    val destination: String,
    val departDate: String,
    val cabin: String,
    val passengers: Int,
    val nearbyDates: List<NearbyDate>
)
