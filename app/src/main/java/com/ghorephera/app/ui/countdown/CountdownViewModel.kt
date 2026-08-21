package com.ghorephera.app.ui.countdown

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghorephera.app.data.model.FlightOffer
import com.ghorephera.app.data.repository.FlightRepository
import com.ghorephera.app.data.repository.GiftRepository
import com.ghorephera.app.data.settings.TripSettings
import com.ghorephera.app.data.settings.TripSettingsRepository
import com.ghorephera.app.util.CountdownParts
import com.ghorephera.app.util.HijriCalendar
import com.ghorephera.app.util.formatCompactDuration
import com.ghorephera.app.util.iftarsRemaining
import com.ghorephera.app.util.remainingUntil
import com.ghorephera.app.util.tickerFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZoneId
import java.time.temporal.ChronoField
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CountdownUiState(
    val settings: TripSettings? = null,
    val parts: CountdownParts = CountdownParts(0, 0, 0, 0, true),
    val hmsLabel: String = "00h 00m 00s",
    val hijriLabel: String = "",
    val gregorianLabel: String = "",
    val iftarsLeft: Int = 0,
    val ramadanDay: Int = 25,
    val giftsBought: Int = 0,
    val giftsTotal: Int = 0,
    val spentUsd: Double = 0.0,
    val budgetUsd: Double = 900.0,
    val cheapest: FlightOffer? = null
)

@HiltViewModel
class CountdownViewModel @Inject constructor(
    tripSettingsRepository: TripSettingsRepository,
    giftRepository: GiftRepository,
    flightRepository: FlightRepository
) : ViewModel() {

    val uiState: StateFlow<CountdownUiState> = combine(
        combine(
            tripSettingsRepository.settings,
            tickerFlow(),
            giftRepository.observeBoughtCount(),
            giftRepository.observeGiftCount()
        ) { settings, now, bought, total -> arrayOf(settings, now, bought, total) },
        combine(
            giftRepository.observeSpentUsd(),
            flightRepository.observeCheapest()
        ) { spent, cheapest -> spent to cheapest }
    ) { left, right ->
        val settings = left[0] as TripSettings
        val now = left[1] as java.time.Instant
        val bought = left[2] as Int
        val total = left[3] as Int
        val spent = right.first
        val cheapest = right.second

        val parts = remainingUntil(settings.departAtEpochMilli, now)
        val hijri = HijriCalendar.fromEpochMilli(settings.departAtEpochMilli)
        val ramadanDay = HijriCalendar.ramadanDayOfMonth(hijri)
            ?: hijri.get(ChronoField.DAY_OF_MONTH)

        CountdownUiState(
            settings = settings,
            parts = parts,
            hmsLabel = formatCompactDuration(parts),
            hijriLabel = settings.hijriLabelOverride ?: HijriCalendar.formatLong(hijri),
            gregorianLabel = HijriCalendar.gregorianLabel(settings.departAtEpochMilli),
            iftarsLeft = iftarsRemaining(
                now = now,
                departEpochMilli = settings.departAtEpochMilli,
                maghribHHmm = settings.maghribTime,
                zone = ZoneId.systemDefault()
            ),
            ramadanDay = ramadanDay.coerceIn(1, 30),
            giftsBought = bought,
            giftsTotal = total,
            spentUsd = spent,
            budgetUsd = settings.budgetUsd,
            cheapest = cheapest
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CountdownUiState())
}
