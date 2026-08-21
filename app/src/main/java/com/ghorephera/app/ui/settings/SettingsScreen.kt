package com.ghorephera.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.ghorephera.app.data.repository.SeedRepository
import com.ghorephera.app.data.settings.TripSettings
import com.ghorephera.app.data.settings.TripSettingsRepository
import com.ghorephera.app.ui.theme.CardCorner
import com.ghorephera.app.ui.theme.DmSans
import com.ghorephera.app.ui.theme.GpBackground
import com.ghorephera.app.ui.theme.GpBorder
import com.ghorephera.app.ui.theme.GpGold
import com.ghorephera.app.ui.theme.GpSurface
import com.ghorephera.app.ui.theme.GpTextPrimary
import com.ghorephera.app.ui.theme.GpTextSecondary
import com.ghorephera.app.ui.theme.InstrumentSerif
import com.ghorephera.app.ui.theme.ScreenHorizontalPadding
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val tripSettingsRepository: TripSettingsRepository,
    private val seedRepository: SeedRepository
) : ViewModel() {
    val settings = tripSettingsRepository.settings

    fun save(transform: (TripSettings) -> TripSettings) {
        viewModelScope.launch {
            tripSettingsRepository.update(transform)
            seedRepository.syncTripRow()
        }
    }
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle(initialValue = null)
    val current = settings ?: return

    var departText by remember { mutableStateOf(formatDepart(current.departAtEpochMilli)) }
    var origin by remember { mutableStateOf(current.originIata) }
    var dest by remember { mutableStateOf(current.destIata) }
    var budget by remember { mutableStateOf(current.budgetUsd.toString()) }
    var rate by remember { mutableStateOf(current.usdToBdt.toString()) }
    var baggage by remember { mutableStateOf(current.baggageKg.toString()) }
    var maghrib by remember { mutableStateOf(current.maghribTime) }
    var hijri by remember { mutableStateOf(current.hijriLabelOverride.orEmpty()) }

    LaunchedEffect(current) {
        departText = formatDepart(current.departAtEpochMilli)
        origin = current.originIata
        dest = current.destIata
        budget = current.budgetUsd.toString()
        rate = current.usdToBdt.toString()
        baggage = current.baggageKg.toString()
        maghrib = current.maghribTime
        hijri = current.hijriLabelOverride.orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GpBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ScreenHorizontalPadding)
            .padding(top = 16.dp, bottom = 40.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Settings", fontFamily = InstrumentSerif, fontSize = 32.sp, color = GpTextPrimary)
            TextButton(onClick = onBack) {
                Text("Done", color = GpGold, fontFamily = DmSans)
            }
        }
        Spacer(Modifier.height(20.dp))
        Field("Departure (yyyy-MM-dd HH:mm)", departText) { departText = it }
        Field("Origin IATA", origin) { origin = it.uppercase() }
        Field("Home IATA", dest) { dest = it.uppercase() }
        Field("Hijri label (optional)", hijri, placeholder = "25 Ramadan 1448") { hijri = it }
        Field("Maghrib time (HH:mm)", maghrib) { maghrib = it }
        Field("Gift budget (USD)", budget, KeyboardType.Decimal) { budget = it }
        Field("USD → BDT rate", rate, KeyboardType.Decimal) { rate = it }
        Field("Baggage allowance (kg)", baggage, KeyboardType.Decimal) { baggage = it }
        Spacer(Modifier.height(16.dp))
        TextButton(
            onClick = {
                val parsed = parseDepart(departText) ?: current.departAtEpochMilli
                viewModel.save {
                    it.copy(
                        departAtEpochMilli = parsed,
                        originIata = origin.take(3),
                        destIata = dest.take(3),
                        budgetUsd = budget.toDoubleOrNull() ?: it.budgetUsd,
                        usdToBdt = rate.toDoubleOrNull() ?: it.usdToBdt,
                        baggageKg = baggage.toDoubleOrNull() ?: it.baggageKg,
                        maghribTime = maghrib,
                        hijriLabelOverride = hijri.ifBlank { null }
                    )
                }
                onBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .background(GpGold, RoundedCornerShape(12.dp))
        ) {
            Text("Save", color = GpBackground, fontFamily = DmSans, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    placeholder: String = "",
    onChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 14.dp)) {
        Text(label, fontFamily = DmSans, fontSize = 12.sp, color = GpTextSecondary)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { if (placeholder.isNotEmpty()) Text(placeholder, color = GpTextSecondary) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GpBorder, RoundedCornerShape(CardCorner)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = GpTextPrimary,
                unfocusedTextColor = GpTextPrimary,
                focusedContainerColor = GpSurface,
                unfocusedContainerColor = GpSurface,
                focusedBorderColor = GpGold,
                unfocusedBorderColor = GpBorder,
                cursorColor = GpGold
            ),
            shape = RoundedCornerShape(CardCorner)
        )
    }
}

private val departFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private fun formatDepart(epochMilli: Long): String =
    Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault()).toLocalDateTime().format(departFormatter)

private fun parseDepart(text: String): Long? = runCatching {
    LocalDateTime.parse(text.trim(), departFormatter).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
}.getOrNull()
