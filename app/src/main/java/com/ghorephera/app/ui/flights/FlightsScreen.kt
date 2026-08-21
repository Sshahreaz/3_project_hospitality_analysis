package com.ghorephera.app.ui.flights

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ghorephera.app.data.model.FlightOffer
import com.ghorephera.app.data.model.NearbyDate
import com.ghorephera.app.data.model.PricePoint
import com.ghorephera.app.ui.components.openCustomTab
import com.ghorephera.app.ui.theme.BlockGap
import com.ghorephera.app.ui.theme.CardCorner
import com.ghorephera.app.ui.theme.CardPadding
import com.ghorephera.app.ui.theme.DmMono
import com.ghorephera.app.ui.theme.DmSans
import com.ghorephera.app.ui.theme.GpBackground
import com.ghorephera.app.ui.theme.GpBorder
import com.ghorephera.app.ui.theme.GpGold
import com.ghorephera.app.ui.theme.GpGoldBorder45
import com.ghorephera.app.ui.theme.GpGoldFill15
import com.ghorephera.app.ui.theme.GpGoldTint10
import com.ghorephera.app.ui.theme.GpSurface
import com.ghorephera.app.ui.theme.GpTeal
import com.ghorephera.app.ui.theme.GpTextPrimary
import com.ghorephera.app.ui.theme.GpTextSecondary
import com.ghorephera.app.ui.theme.GpWhite14
import com.ghorephera.app.ui.theme.InstrumentSerif
import com.ghorephera.app.ui.theme.PillCorner
import com.ghorephera.app.ui.theme.ScreenHorizontalPadding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FlightsScreen(viewModel: FlightsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val settings = state.settings
    val meta = state.meta
    val origin = settings?.originIata ?: meta?.origin ?: "JFK"
    val dest = settings?.destIata ?: meta?.destination ?: "DAC"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GpBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ScreenHorizontalPadding)
            .padding(top = 16.dp, bottom = 120.dp)
    ) {
        RouteCard(
            origin = origin,
            dest = dest,
            departLabel = formatDepartLabel(state.selectedDate),
            cabin = meta?.cabin ?: "Economy",
            passengers = meta?.passengers ?: 1
        )
        Spacer(Modifier.height(BlockGap))

        Text(
            text = "CHEAPEST NEARBY DATES",
            fontFamily = DmMono,
            fontSize = 10.sp,
            letterSpacing = 0.14.em,
            color = GpTextSecondary
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (meta?.nearbyDates ?: emptyList()).forEach { nearby ->
                DateChip(
                    nearby = nearby,
                    selected = nearby.date == state.selectedDate,
                    onClick = { viewModel.selectDate(nearby.date) }
                )
            }
        }
        Spacer(Modifier.height(BlockGap))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FlightSort.entries.forEach { mode ->
                SortPill(
                    label = when (mode) {
                        FlightSort.Cheapest -> "Cheapest"
                        FlightSort.Fastest -> "Fastest"
                        FlightSort.ArrivesEarliest -> "Arrives earliest"
                    },
                    selected = state.sort == mode,
                    onClick = { viewModel.setSort(mode) }
                )
            }
        }
        Spacer(Modifier.height(18.dp))

        state.offers.forEach { offer ->
            FlightCard(
                offer = offer,
                expanded = state.expandedId == offer.id,
                onToggle = { viewModel.toggleExpand(offer.id) },
                onBook = { openCustomTab(context, offer.bookingUrl) }
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(8.dp))
        PriceAlertCard(
            enabled = settings?.priceAlertEnabled == true,
            threshold = settings?.priceAlertThreshold ?: 1000.0,
            history = state.history,
            onToggle = { viewModel.setPriceAlertEnabled(it) }
        )
    }
}

@Composable
private fun RouteCard(
    origin: String,
    dest: String,
    departLabel: String,
    cabin: String,
    passengers: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardCorner))
            .background(GpSurface)
            .border(1.dp, GpBorder, RoundedCornerShape(CardCorner))
            .padding(CardPadding)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(origin, fontFamily = InstrumentSerif, fontSize = 26.sp, color = GpTextPrimary)
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(GpBorder)
            )
            Text(
                text = " 1 stop ",
                fontFamily = DmMono,
                fontSize = 11.sp,
                color = GpTextSecondary
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(GpBorder)
            )
            Spacer(Modifier.width(12.dp))
            Text(dest, fontFamily = InstrumentSerif, fontSize = 26.sp, color = GpTextPrimary)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Depart $departLabel",
            fontFamily = DmSans,
            fontSize = 13.sp,
            color = GpTextSecondary
        )
        Text(
            text = "$passengers adult · $cabin",
            fontFamily = DmSans,
            fontSize = 13.sp,
            color = GpTextSecondary
        )
    }
}

@Composable
private fun DateChip(nearby: NearbyDate, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(shape)
            .background(if (selected) GpGoldTint10 else GpSurface)
            .border(1.dp, if (selected) GpGold else GpBorder, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = formatChipDay(nearby.date),
            fontFamily = DmSans,
            fontSize = 13.sp,
            color = if (selected) GpGold else GpTextPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "$${nearby.priceUsd.roundToInt()}",
            fontFamily = InstrumentSerif,
            fontSize = 18.sp,
            color = if (selected) GpGold else GpTextPrimary
        )
    }
}

@Composable
private fun SortPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(PillCorner)
    Text(
        text = label,
        fontFamily = DmSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        color = if (selected) GpGold else GpTextSecondary,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) GpGoldFill15 else GpSurface)
            .border(1.dp, if (selected) GpGoldBorder45 else GpBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}

@Composable
private fun FlightCard(
    offer: FlightOffer,
    expanded: Boolean,
    onToggle: () -> Unit,
    onBook: () -> Unit
) {
    val shape = RoundedCornerShape(CardCorner)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GpSurface)
            .border(1.dp, if (expanded) GpGoldBorder45 else GpBorder, shape)
            .clickable(onClick = onToggle)
            .animateContentSize()
            .padding(CardPadding)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = offer.airline,
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.5.sp,
                    color = GpTextPrimary
                )
                Text(
                    text = "${offer.departLocal} → ${offer.arriveLocal}",
                    fontFamily = DmMono,
                    fontSize = 12.sp,
                    color = GpTextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${offer.priceUsd.roundToInt()}",
                    fontFamily = InstrumentSerif,
                    fontSize = 24.sp,
                    color = GpTextPrimary
                )
                Text(
                    text = deltaLabel(offer.weekDelta),
                    fontFamily = DmSans,
                    fontSize = 12.sp,
                    color = when {
                        offer.weekDelta < 0 -> GpTeal
                        offer.weekDelta > 0 -> GpTextSecondary
                        else -> GpTextSecondary
                    }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = buildString {
                append(formatDuration(offer.durationMin))
                append(" · ")
                append(if (offer.stops == 0) "nonstop" else "${offer.stops} stop")
                offer.stopIata?.let { append(" $it") }
                append(" · ")
                append(offer.baggage)
            },
            fontFamily = DmMono,
            fontSize = 11.sp,
            color = GpTextSecondary
        )

        if (expanded) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = GpBorder)
            DetailRow("Extra bag (23kg)", "$${offer.extraBagUsd.roundToInt()}")
            DetailRow("Layover", offer.layover ?: "—")
            DetailRow("Arrival in Dhaka", offer.arriveDhaka)
            if (!offer.iftarNote.isNullOrBlank()) {
                Text(
                    text = "Iftar on board",
                    fontFamily = DmSans,
                    fontSize = 13.sp,
                    color = GpTeal,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    text = offer.iftarNote,
                    fontFamily = DmSans,
                    fontSize = 12.sp,
                    color = GpTextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(GpGold)
                    .clickable(onClick = onBook)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Book on ${bookingSite(offer.airline)}",
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = GpBackground
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontFamily = DmSans, fontSize = 13.sp, color = GpTextSecondary)
        Text(value, fontFamily = DmMono, fontSize = 12.sp, color = GpTextPrimary)
    }
}

@Composable
private fun PriceAlertCard(
    enabled: Boolean,
    threshold: Double,
    history: List<PricePoint>,
    onToggle: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardCorner))
            .background(GpSurface)
            .border(1.dp, GpBorder, RoundedCornerShape(CardCorner))
            .padding(CardPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Price alert", fontFamily = InstrumentSerif, fontSize = 23.sp, color = GpTextPrimary)
                Text(
                    text = "Ping me under $${threshold.roundToInt()}",
                    fontFamily = DmSans,
                    fontSize = 13.sp,
                    color = GpTextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            val shape = RoundedCornerShape(PillCorner)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (enabled) GpTeal else GpBorder)
                    .clickable { onToggle(!enabled) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (enabled) "On" else "Off",
                    fontFamily = DmMono,
                    fontSize = 11.sp,
                    color = if (enabled) GpBackground else GpTextSecondary
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Sparkline(history)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("12 weeks ago", fontFamily = DmMono, fontSize = 10.sp, color = GpTextSecondary)
            Text("today", fontFamily = DmMono, fontSize = 10.sp, color = GpTextSecondary)
        }
    }
}

@Composable
private fun Sparkline(history: List<PricePoint>) {
    val points = history.takeLast(12)
    val max = points.maxOfOrNull { it.priceUsd } ?: 1.0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        points.forEachIndexed { index, point ->
            val frac = (point.priceUsd / max).toFloat().coerceIn(0.15f, 1f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .height((48 * frac).dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (index == points.lastIndex) GpGold else GpWhite14)
            )
        }
        if (points.isEmpty()) {
            repeat(12) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(GpWhite14)
                )
            }
        }
    }
}

private fun deltaLabel(delta: Double): String = when {
    delta < 0 -> "↓ $${(-delta).roundToInt()} this week"
    delta > 0 -> "↑ $${delta.roundToInt()}"
    else -> "steady"
}

private fun formatDuration(min: Int): String {
    val h = min / 60
    val m = min % 60
    return "${h}h ${m.toString().padStart(2, '0')}m"
}

private fun bookingSite(airline: String): String = when {
    airline.contains("Turkish", true) -> "turkishairlines.com"
    airline.contains("Etihad", true) -> "etihad.com"
    airline.contains("Qatar", true) -> "qatarairways.com"
    airline.contains("Emirates", true) -> "emirates.com"
    else -> "airline site"
}

private fun formatChipDay(iso: String): String = runCatching {
    LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("EEE d", Locale.ENGLISH))
}.getOrElse { iso }

private fun formatDepartLabel(iso: String): String = runCatching {
    LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH))
}.getOrElse { iso }
