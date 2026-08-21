package com.ghorephera.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey val id: Long = 1L,
    val departAtUtc: Long,
    val originIata: String,
    val destIata: String,
    val budgetUsd: Double,
    val usdToBdt: Double,
    val baggageKg: Double,
    val maghribTime: String
)

@Entity(tableName = "people")
data class Person(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val relationship: String,
    val photoUri: String? = null
)

@Entity(
    tableName = "gifts",
    foreignKeys = [ForeignKey(
        entity = Person::class,
        parentColumns = ["id"],
        childColumns = ["personId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("personId")]
)
data class Gift(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long,
    val name: String,
    val priceUsd: Double,
    val note: String? = null,
    val shop: String? = null,
    val bought: Boolean = false
)

@Entity(tableName = "souvenirs")
data class Souvenir(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val note: String? = null,
    val weightKg: Double,
    val priceUsd: Double? = null,
    val packed: Boolean = false
)

@Entity(tableName = "flight_offers")
data class FlightOffer(
    @PrimaryKey val id: String,
    val airline: String,
    val priceUsd: Double,
    val departLocal: String,
    val arriveLocal: String,
    val durationMin: Int,
    val stops: Int,
    val stopIata: String?,
    val baggage: String,
    val extraBagUsd: Double,
    val layover: String?,
    val iftarNote: String?,
    val bookingUrl: String,
    val weekDelta: Double,
    val departDate: String,
    val arriveDhaka: String
)

@Entity(tableName = "price_points")
data class PricePoint(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekStart: String,
    val priceUsd: Double
)
