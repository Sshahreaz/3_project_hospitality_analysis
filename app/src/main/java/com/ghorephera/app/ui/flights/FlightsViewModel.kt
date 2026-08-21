package com.ghorephera.app.ui.flights

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ghorephera.app.data.model.FlightOffer
import com.ghorephera.app.data.model.FlightSeedMeta
import com.ghorephera.app.data.model.NearbyDate
import com.ghorephera.app.data.model.PricePoint
import com.ghorephera.app.data.repository.FlightRepository
import com.ghorephera.app.data.settings.TripSettings
import com.ghorephera.app.data.settings.TripSettingsRepository
import com.ghorephera.app.data.work.PriceAlertWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FlightSort { Cheapest, Fastest, ArrivesEarliest }

data class FlightsUiState(
    val settings: TripSettings? = null,
    val meta: FlightSeedMeta? = null,
    val offers: List<FlightOffer> = emptyList(),
    val history: List<PricePoint> = emptyList(),
    val selectedDate: String = "2027-03-04",
    val sort: FlightSort = FlightSort.Cheapest,
    val expandedId: String? = null
)

@HiltViewModel
class FlightsViewModel @Inject constructor(
    application: Application,
    private val flightRepository: FlightRepository,
    private val tripSettingsRepository: TripSettingsRepository
) : AndroidViewModel(application) {

    private val selectedDate = MutableStateFlow("2027-03-04")
    private val sort = MutableStateFlow(FlightSort.Cheapest)
    private val expandedId = MutableStateFlow<String?>(null)
    private val meta = flightRepository.loadSeedMeta()

    val uiState: StateFlow<FlightsUiState> = combine(
        tripSettingsRepository.settings,
        flightRepository.observeOffers(),
        flightRepository.observePriceHistory(),
        selectedDate,
        sort,
        expandedId
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val settings = values[0] as TripSettings
        val offers = values[1] as List<FlightOffer>
        val history = values[2] as List<PricePoint>
        val date = values[3] as String
        val sortMode = values[4] as FlightSort
        val expanded = values[5] as String?

        val sorted = when (sortMode) {
            FlightSort.Cheapest -> offers.sortedBy { it.priceUsd }
            FlightSort.Fastest -> offers.sortedBy { it.durationMin }
            FlightSort.ArrivesEarliest -> offers.sortedBy { it.arriveLocal }
        }

        FlightsUiState(
            settings = settings,
            meta = meta,
            offers = sorted,
            history = history,
            selectedDate = date,
            sort = sortMode,
            expandedId = expanded
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FlightsUiState(meta = meta))

    fun selectDate(date: String) {
        selectedDate.value = date
    }

    fun setSort(mode: FlightSort) {
        sort.value = mode
    }

    fun toggleExpand(id: String) {
        expandedId.value = if (expandedId.value == id) null else id
    }

    fun setPriceAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            tripSettingsRepository.update { it.copy(priceAlertEnabled = enabled) }
            PriceAlertWorker.setEnabled(getApplication(), enabled)
        }
    }

    fun setPriceAlertThreshold(threshold: Double) {
        viewModelScope.launch {
            tripSettingsRepository.update { it.copy(priceAlertThreshold = threshold) }
        }
    }
}

/** combine for 6 flows */
private fun <T1, T2, T3, T4, T5, T6, R> combine(
    f1: kotlinx.coroutines.flow.Flow<T1>,
    f2: kotlinx.coroutines.flow.Flow<T2>,
    f3: kotlinx.coroutines.flow.Flow<T3>,
    f4: kotlinx.coroutines.flow.Flow<T4>,
    f5: kotlinx.coroutines.flow.Flow<T5>,
    f6: kotlinx.coroutines.flow.Flow<T6>,
    transform: suspend (Array<*>) -> R
): kotlinx.coroutines.flow.Flow<R> = kotlinx.coroutines.flow.combine(
    kotlinx.coroutines.flow.combine(f1, f2, f3, f4) { a, b, c, d -> arrayOf<Any?>(a, b, c, d) },
    kotlinx.coroutines.flow.combine(f5, f6) { e, f -> arrayOf<Any?>(e, f) }
) { left, right ->
    transform(arrayOf(left[0], left[1], left[2], left[3], right[0], right[1]))
}
