package com.ghorephera.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ghorephera.app.ui.navigation.Destinations
import com.ghorephera.app.ui.theme.DmMono
import com.ghorephera.app.ui.theme.DmSans
import com.ghorephera.app.ui.theme.GpBackground
import com.ghorephera.app.ui.theme.GpGold
import com.ghorephera.app.ui.theme.GpTextPrimary
import com.ghorephera.app.ui.theme.GpTextSecondary
import com.ghorephera.app.ui.theme.GpTextTertiary
import com.ghorephera.app.ui.theme.InstrumentSerif
import com.ghorephera.app.ui.theme.ScreenHorizontalPadding

@Composable
fun GpBottomBar(
    currentRoute: String?,
    onNavigate: (Destinations) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, GpBackground)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Destinations.bottomBar.forEach { dest ->
                val selected = currentRoute == dest.route
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onNavigate(dest) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (selected) GpGold else Color.Transparent)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = dest.label,
                        fontFamily = DmSans,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        fontSize = 12.sp,
                        color = if (selected) GpGold else GpTextTertiary
                    )
                }
            }
        }
    }
}

@Composable
fun SectionEyebrow(left: String, right: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = left.uppercase(),
            fontFamily = DmMono,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 0.14.em,
            color = GpTextSecondary
        )
        Text(
            text = right,
            fontFamily = DmMono,
            fontSize = 11.sp,
            color = GpTextSecondary
        )
    }
}

@Composable
fun ComingSoonScreen(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GpBackground)
            .padding(horizontal = ScreenHorizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontFamily = InstrumentSerif, fontSize = 32.sp, color = GpTextPrimary)
            Text(
                subtitle,
                fontFamily = DmSans,
                fontSize = 14.sp,
                color = GpTextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
