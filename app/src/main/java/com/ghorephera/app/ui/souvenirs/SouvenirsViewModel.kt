package com.ghorephera.app.ui.souvenirs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghorephera.app.data.model.Souvenir
import com.ghorephera.app.data.repository.SouvenirRepository
import com.ghorephera.app.data.settings.TripSettings
import com.ghorephera.app.data.settings.TripSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SouvenirsUiState(
    val settings: TripSettings? = null,
    val items: List<Souvenir> = emptyList(),
    val totalKg: Double = 0.0
)

@HiltViewModel
class SouvenirsViewModel @Inject constructor(
    private val souvenirRepository: SouvenirRepository,
    tripSettingsRepository: TripSettingsRepository
) : ViewModel() {

    private var lastDeleted: Souvenir? = null

    val uiState: StateFlow<SouvenirsUiState> = combine(
        tripSettingsRepository.settings,
        souvenirRepository.observeAll()
    ) { settings, items ->
        SouvenirsUiState(
            settings = settings,
            items = items,
            totalKg = items.sumOf { it.weightKg }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SouvenirsUiState())

    fun setPacked(item: Souvenir, packed: Boolean) {
        viewModelScope.launch { souvenirRepository.setPacked(item.id, packed) }
    }

    fun delete(item: Souvenir, onDeleted: () -> Unit) {
        viewModelScope.launch {
            lastDeleted = item
            souvenirRepository.delete(item)
            onDeleted()
        }
    }

    fun undoDelete() {
        val item = lastDeleted ?: return
        viewModelScope.launch {
            souvenirRepository.insert(item.copy(id = 0))
            lastDeleted = null
        }
    }

    fun add(name: String, note: String?, weightKg: Double, priceUsd: Double?) {
        viewModelScope.launch {
            souvenirRepository.insert(
                Souvenir(name = name, note = note, weightKg = weightKg, priceUsd = priceUsd)
            )
        }
    }
}
