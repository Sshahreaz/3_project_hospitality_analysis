package com.ghorephera.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tripDataStore: DataStore<Preferences> by preferencesDataStore("trip_settings")

data class TripSettings(
    val departAtEpochMilli: Long,
    val originIata: String,
    val destIata: String,
    val budgetUsd: Double,
    val usdToBdt: Double,
    val baggageKg: Double,
    val maghribTime: String,
    val priceAlertEnabled: Boolean,
    val priceAlertThreshold: Double,
    val hijriLabelOverride: String?
)

@Singleton
class TripSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val DEPART = longPreferencesKey("depart_at")
        val ORIGIN = stringPreferencesKey("origin_iata")
        val DEST = stringPreferencesKey("dest_iata")
        val BUDGET = doublePreferencesKey("budget_usd")
        val RATE = doublePreferencesKey("usd_to_bdt")
        val BAG = doublePreferencesKey("baggage_kg")
        val MAGHRIB = stringPreferencesKey("maghrib_time")
        val ALERT = booleanPreferencesKey("price_alert_enabled")
        val THRESHOLD = doublePreferencesKey("price_alert_threshold")
        val HIJRI = stringPreferencesKey("hijri_label_override")
    }

    val settings: Flow<TripSettings> = context.tripDataStore.data.map { p ->
        TripSettings(
            departAtEpochMilli = p[Keys.DEPART] ?: DEFAULT_DEPART,
            originIata = p[Keys.ORIGIN] ?: "JFK",
            destIata = p[Keys.DEST] ?: "DAC",
            budgetUsd = p[Keys.BUDGET] ?: 900.0,
            usdToBdt = p[Keys.RATE] ?: 122.0,
            baggageKg = p[Keys.BAG] ?: 46.0,
            maghribTime = p[Keys.MAGHRIB] ?: "18:20",
            priceAlertEnabled = p[Keys.ALERT] ?: false,
            priceAlertThreshold = p[Keys.THRESHOLD] ?: 1000.0,
            hijriLabelOverride = p[Keys.HIJRI]
        )
    }

    suspend fun update(transform: (TripSettings) -> TripSettings) {
        context.tripDataStore.edit { p ->
            val cur = TripSettings(
                departAtEpochMilli = p[Keys.DEPART] ?: DEFAULT_DEPART,
                originIata = p[Keys.ORIGIN] ?: "JFK",
                destIata = p[Keys.DEST] ?: "DAC",
                budgetUsd = p[Keys.BUDGET] ?: 900.0,
                usdToBdt = p[Keys.RATE] ?: 122.0,
                baggageKg = p[Keys.BAG] ?: 46.0,
                maghribTime = p[Keys.MAGHRIB] ?: "18:20",
                priceAlertEnabled = p[Keys.ALERT] ?: false,
                priceAlertThreshold = p[Keys.THRESHOLD] ?: 1000.0,
                hijriLabelOverride = p[Keys.HIJRI]
            )
            val n = transform(cur)
            p[Keys.DEPART] = n.departAtEpochMilli
            p[Keys.ORIGIN] = n.originIata
            p[Keys.DEST] = n.destIata
            p[Keys.BUDGET] = n.budgetUsd
            p[Keys.RATE] = n.usdToBdt
            p[Keys.BAG] = n.baggageKg
            p[Keys.MAGHRIB] = n.maghribTime
            p[Keys.ALERT] = n.priceAlertEnabled
            p[Keys.THRESHOLD] = n.priceAlertThreshold
            if (n.hijriLabelOverride != null) p[Keys.HIJRI] = n.hijriLabelOverride else p.remove(Keys.HIJRI)
        }
    }

    companion object {
        val DEFAULT_DEPART: Long = LocalDateTime.of(2027, 3, 4, 2, 15)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}
