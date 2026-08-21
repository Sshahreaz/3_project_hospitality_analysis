package com.ghorephera.app.ui.gifts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghorephera.app.data.model.Gift
import com.ghorephera.app.data.model.Person
import com.ghorephera.app.data.repository.GiftRepository
import com.ghorephera.app.data.settings.TripSettings
import com.ghorephera.app.data.settings.TripSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PersonGifts(
    val person: Person,
    val gifts: List<Gift>
) {
    val bought: Int get() = gifts.count { it.bought }
    val total: Int get() = gifts.size
}

data class GiftsUiState(
    val settings: TripSettings? = null,
    val people: List<PersonGifts> = emptyList(),
    val expandedPersonId: Long? = null,
    val spentUsd: Double = 0.0,
    val boughtCount: Int = 0,
    val totalCount: Int = 0
)

@HiltViewModel
class GiftsViewModel @Inject constructor(
    private val giftRepository: GiftRepository,
    tripSettingsRepository: TripSettingsRepository
) : ViewModel() {

    private val expandedId = MutableStateFlow<Long?>(null)
    private var lastDeletedGift: Gift? = null

    val uiState: StateFlow<GiftsUiState> = combine(
        tripSettingsRepository.settings,
        giftRepository.observePeople(),
        giftRepository.observeGifts(),
        giftRepository.observeSpentUsd(),
        giftRepository.observeBoughtCount(),
        giftRepository.observeGiftCount(),
        expandedId
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val settings = values[0] as TripSettings
        val people = values[1] as List<Person>
        val gifts = values[2] as List<Gift>
        val spent = values[3] as Double
        val bought = values[4] as Int
        val total = values[5] as Int
        val expanded = values[6] as Long?

        val grouped = people.map { person ->
            PersonGifts(person, gifts.filter { it.personId == person.id })
        }
        GiftsUiState(
            settings = settings,
            people = grouped,
            expandedPersonId = expanded ?: people.firstOrNull()?.id,
            spentUsd = spent,
            boughtCount = bought,
            totalCount = total
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GiftsUiState())

    fun toggleExpanded(personId: Long) {
        expandedId.value = if (expandedId.value == personId) null else personId
    }

    fun setBought(gift: Gift, bought: Boolean) {
        viewModelScope.launch { giftRepository.setBought(gift.id, bought) }
    }

    fun deleteGift(gift: Gift, onDeleted: () -> Unit) {
        viewModelScope.launch {
            lastDeletedGift = gift
            giftRepository.deleteGift(gift)
            onDeleted()
        }
    }

    fun undoDelete() {
        val gift = lastDeletedGift ?: return
        viewModelScope.launch {
            giftRepository.insertGift(gift.copy(id = 0))
            lastDeletedGift = null
        }
    }

    fun addGift(personId: Long, name: String, priceUsd: Double, note: String?, shop: String?) {
        viewModelScope.launch {
            giftRepository.insertGift(
                Gift(personId = personId, name = name, priceUsd = priceUsd, note = note, shop = shop)
            )
        }
    }

    fun addPerson(name: String, relationship: String) {
        viewModelScope.launch {
            val id = giftRepository.insertPerson(Person(name = name, relationship = relationship))
            expandedId.value = id
        }
    }
}

private fun <T1, T2, T3, T4, T5, T6, T7, R> combine(
    f1: kotlinx.coroutines.flow.Flow<T1>,
    f2: kotlinx.coroutines.flow.Flow<T2>,
    f3: kotlinx.coroutines.flow.Flow<T3>,
    f4: kotlinx.coroutines.flow.Flow<T4>,
    f5: kotlinx.coroutines.flow.Flow<T5>,
    f6: kotlinx.coroutines.flow.Flow<T6>,
    f7: kotlinx.coroutines.flow.Flow<T7>,
    transform: suspend (Array<*>) -> R
): kotlinx.coroutines.flow.Flow<R> = kotlinx.coroutines.flow.combine(
    kotlinx.coroutines.flow.combine(f1, f2, f3, f4) { a, b, c, d -> arrayOf<Any?>(a, b, c, d) },
    kotlinx.coroutines.flow.combine(f5, f6, f7) { e, f, g -> arrayOf<Any?>(e, f, g) }
) { left, right ->
    transform(arrayOf(left[0], left[1], left[2], left[3], right[0], right[1], right[2]))
}
