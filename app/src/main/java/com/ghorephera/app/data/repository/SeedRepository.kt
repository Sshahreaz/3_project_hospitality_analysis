package com.ghorephera.app.data.repository

import android.content.Context
import com.ghorephera.app.data.local.AppDatabase
import com.ghorephera.app.data.model.FlightOffer
import com.ghorephera.app.data.model.FlightSeedMeta
import com.ghorephera.app.data.model.Gift
import com.ghorephera.app.data.model.NearbyDate
import com.ghorephera.app.data.model.Person
import com.ghorephera.app.data.model.PricePoint
import com.ghorephera.app.data.model.Souvenir
import com.ghorephera.app.data.model.Trip
import com.ghorephera.app.data.settings.TripSettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONObject

@Singleton
class SeedRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: AppDatabase,
    private val tripSettings: TripSettingsRepository
) {
    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        if (db.personDao().observeAll().first().isEmpty()) {
            seedPeopleAndGifts()
            seedSouvenirs()
        }
        if (db.flightDao().observeAll().first().isEmpty()) {
            loadFlightsFromAssets()
        }
        syncTripRow()
    }

    suspend fun reloadFlightsFromSeed() = withContext(Dispatchers.IO) {
        db.flightDao().clear()
        db.pricePointDao().clear()
        loadFlightsFromAssets()
    }

    suspend fun syncTripRow() {
        val s = tripSettings.settings.first()
        db.tripDao().upsert(
            Trip(
                id = 1L,
                departAtUtc = s.departAtEpochMilli,
                originIata = s.originIata,
                destIata = s.destIata,
                budgetUsd = s.budgetUsd,
                usdToBdt = s.usdToBdt,
                baggageKg = s.baggageKg,
                maghribTime = s.maghribTime
            )
        )
    }

    fun loadFlightSeedMeta(): FlightSeedMeta {
        val root = JSONObject(context.assets.open("flights.json").bufferedReader().use { it.readText() })
        val route = root.getJSONObject("route")
        val nearby = root.getJSONArray("nearbyDates")
        val dates = buildList {
            for (i in 0 until nearby.length()) {
                val d = nearby.getJSONObject(i)
                add(NearbyDate(date = d.getString("date"), priceUsd = d.getDouble("priceUsd")))
            }
        }
        return FlightSeedMeta(
            origin = route.getString("origin"),
            destination = route.getString("destination"),
            departDate = route.getString("departDate"),
            cabin = route.getString("cabin"),
            passengers = route.getInt("passengers"),
            nearbyDates = dates
        )
    }

    private suspend fun seedPeopleAndGifts() {
        val people = listOf(
            Person(name = "Amma", relationship = "Mother"),
            Person(name = "Abba", relationship = "Father"),
            Person(name = "Nusrat", relationship = "Younger sister"),
            Person(name = "Rafi", relationship = "Nephew, 7")
        )
        val gifts = mapOf(
            "Amma" to listOf("Jamdani-style saree" to 120.0, "Attar set" to 45.0, "Silver tasbih" to 30.0),
            "Abba" to listOf("Leather-strap watch" to 140.0, "Kashmiri shawl" to 85.0),
            "Nusrat" to listOf("Wireless headphones" to 99.0, "Assorted chocolates" to 25.0),
            "Rafi" to listOf("Lego set" to 60.0)
        )
        people.forEach { person ->
            val id = db.personDao().insert(person)
            gifts[person.name].orEmpty().forEach { (name, price) ->
                db.giftDao().insert(Gift(personId = id, name = name, priceUsd = price))
            }
        }
    }

    private suspend fun seedSouvenirs() {
        listOf(
            Souvenir(name = "Jamdani fabric", note = "Mirpur Benarasi Palli", weightKg = 1.2),
            Souvenir(name = "Sylhet tea", note = "ask Mama for the good one", weightKg = 2.0),
            Souvenir(name = "Dry sweets & mishti", note = "buy last day only", weightKg = 3.5),
            Souvenir(name = "Panjabi x3", note = "Aarong, New Market", weightKg = 1.4),
            Souvenir(name = "Nakshi kantha", note = "gift for Sam", weightKg = 2.2),
            Souvenir(name = "Achar jars", note = "double-bag these", weightKg = 1.8)
        ).forEach { db.souvenirDao().insert(it) }
    }

    private suspend fun loadFlightsFromAssets() {
        val root = JSONObject(context.assets.open("flights.json").bufferedReader().use { it.readText() })
        val offersJson = root.getJSONArray("offers")
        val offers = buildList {
            for (i in 0 until offersJson.length()) {
                val o = offersJson.getJSONObject(i)
                add(
                    FlightOffer(
                        id = o.getString("id"),
                        airline = o.getString("airline"),
                        priceUsd = o.getDouble("priceUsd"),
                        departLocal = o.getString("departLocal"),
                        arriveLocal = o.getString("arriveLocal"),
                        durationMin = o.getInt("durationMin"),
                        stops = o.getInt("stops"),
                        stopIata = o.optString("stopIata").ifBlank { null },
                        baggage = o.getString("baggage"),
                        extraBagUsd = o.getDouble("extraBagUsd"),
                        layover = o.optString("layover").ifBlank { null },
                        iftarNote = o.optString("iftarNote").ifBlank { null },
                        bookingUrl = o.getString("bookingUrl"),
                        weekDelta = o.getDouble("weekDelta"),
                        departDate = o.getString("departDate"),
                        arriveDhaka = o.getString("arriveDhaka")
                    )
                )
            }
        }
        db.flightDao().upsertAll(offers)
        val history = root.getJSONArray("priceHistory")
        val points = buildList {
            for (i in 0 until history.length()) {
                val p = history.getJSONObject(i)
                add(PricePoint(weekStart = p.getString("weekStart"), priceUsd = p.getDouble("priceUsd")))
            }
        }
        db.pricePointDao().upsertAll(points)
    }
}
