package com.ghorephera.app.ui.countdown

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ghorephera.app.R
import com.ghorephera.app.ui.components.SectionEyebrow
import com.ghorephera.app.ui.theme.BlockGap
import com.ghorephera.app.ui.theme.CardCorner
import com.ghorephera.app.ui.theme.CardPadding
import com.ghorephera.app.ui.theme.DmMono
import com.ghorephera.app.ui.theme.DmSans
import com.ghorephera.app.ui.theme.GpBackground
import com.ghorephera.app.ui.theme.GpBorder
import com.ghorephera.app.ui.theme.GpCellIdle
import com.ghorephera.app.ui.theme.GpCellIdleText
import com.ghorephera.app.ui.theme.GpGold
import com.ghorephera.app.ui.theme.GpGoldBorder28
import com.ghorephera.app.ui.theme.GpGoldTint02
import com.ghorephera.app.ui.theme.GpGoldTint10
import com.ghorephera.app.ui.theme.GpGradientEnd
import com.ghorephera.app.ui.theme.GpGradientStart
import com.ghorephera.app.ui.theme.GpSurface
import com.ghorephera.app.ui.theme.GpTeal
import com.ghorephera.app.ui.theme.GpTealTint
import com.ghorephera.app.ui.theme.GpTextPrimary
import com.ghorephera.app.ui.theme.GpTextSecondary
import com.ghorephera.app.ui.theme.HeroCorner
import com.ghorephera.app.ui.theme.InstrumentSerif
import com.ghorephera.app.ui.theme.PillCorner
import com.ghorephera.app.ui.theme.ScreenHorizontalPadding
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CountdownScreen(
    onOpenSettings: () -> Unit,
    onOpenFlights: () -> Unit,
    viewModel: CountdownViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dest = state.settings?.destIata ?: "DAC"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GpGradientStart, GpGradientEnd, GpBackground)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenHorizontalPadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onOpenSettings) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings),
                    contentDescription = "Settings",
                    tint = GpTextSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenHorizontalPadding)
                .padding(bottom = 120.dp)
        ) {
            SectionEyebrow(left = "Going home", right = dest)
            Spacer(Modifier.height(14.dp))
            HeroCard(state = state, onLongPress = onOpenSettings)
            Spacer(Modifier.height(BlockGap))
            RamadanGrid(departureDay = state.ramadanDay)
            Spacer(Modifier.height(BlockGap))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    figure = "${state.giftsBought}/${state.giftsTotal}",
                    label = "gifts bought"
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    figure = "$${state.spentUsd.roundToInt()}",
                    label = "of $${state.budgetUsd.roundToInt()}"
                )
            }
            Spacer(Modifier.height(BlockGap))
            BestFareBanner(
                airline = state.cheapest?.airline ?: "Turkish Airlines",
                price = state.cheapest?.priceUsd?.roundToInt() ?: 1088,
                onClick = onOpenFlights
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HeroCard(state: CountdownUiState, onLongPress: () -> Unit) {
    val shape = RoundedCornerShape(HeroCorner)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(GpGoldTint10, GpGoldTint02)))
            .border(1.dp, GpGoldBorder28, shape)
            .combinedClickable(onClick = {}, onLongClick = onLongPress)
            .padding(CardPadding)
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = state.parts.days.toString(),
                fontFamily = InstrumentSerif,
                fontSize = 112.sp,
                lineHeight = (112 * 0.82f).sp,
                color = GpGold,
                modifier = Modifier.alignByBaseline()
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "days",
                fontFamily = DmSans,
                fontSize = 15.sp,
                color = GpTextSecondary,
                modifier = Modifier.alignByBaseline().padding(bottom = 10.dp)
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .border(1.dp, GpGoldBorder28, RoundedCornerShape(PillCorner))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "${state.iftarsLeft} iftars left",
                    fontFamily = DmMono,
                    fontSize = 11.sp,
                    color = GpGold
                )
            }
        }
        Text(
            text = state.hmsLabel,
            fontFamily = DmMono,
            fontSize = 13.sp,
            color = GpTextSecondary,
            modifier = Modifier.padding(top = 4.dp)
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 16.dp),
            thickness = 1.dp,
            color = GpBorder
        )
        Text(
            text = state.hijriLabel.ifBlank { "25 Ramadan 1448" },
            fontFamily = InstrumentSerif,
            fontSize = 23.sp,
            color = GpTextPrimary
        )
        Text(
            text = state.gregorianLabel.ifBlank { "Thu 4 March 2027 · 02:15 departure" },
            fontFamily = DmSans,
            fontSize = 12.5.sp,
            color = GpTextSecondary,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun RamadanGrid(departureDay: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "RAMADAN 1448",
                fontFamily = DmMono,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 0.14.em,
                color = GpTextSecondary
            )
            Text(
                text = "flying on the 25th",
                fontFamily = DmMono,
                fontSize = 11.sp,
                color = GpTextSecondary
            )
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            (1..30).chunked(10).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    row.forEach { day ->
                        val departure = day == departureDay
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (departure) GpGold else GpCellIdle),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$day",
                                fontFamily = DmMono,
                                fontSize = 10.sp,
                                color = if (departure) GpBackground else GpCellIdleText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(figure: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(CardCorner))
            .background(GpSurface)
            .border(1.dp, GpBorder, RoundedCornerShape(CardCorner))
            .padding(CardPadding)
    ) {
        Text(text = figure, fontFamily = InstrumentSerif, fontSize = 30.sp, color = GpTextPrimary)
        Text(
            text = label,
            fontFamily = DmSans,
            fontSize = 12.sp,
            color = GpTextSecondary,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun BestFareBanner(airline: String, price: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardCorner))
            .background(GpTealTint)
            .border(1.dp, GpTeal.copy(alpha = 0.35f), RoundedCornerShape(CardCorner))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "BEST FARE RIGHT NOW",
                fontFamily = DmMono,
                fontSize = 10.sp,
                letterSpacing = 0.14.em,
                color = GpTeal
            )
            Text(
                text = "$airline · $${String.format(Locale.US, "%,d", price)}",
                fontFamily = DmSans,
                fontWeight = FontWeight.Medium,
                fontSize = 14.5.sp,
                color = GpTextPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Text(text = "Flights →", fontFamily = DmSans, fontSize = 13.sp, color = GpTeal)
    }
}
