package com.ghorephera.app.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ghorephera.app.ui.theme.GpBackground
import com.ghorephera.app.ui.theme.GpGold

@Composable
fun GpCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    checkedColor: Color = GpGold,
    size: Dp = 19.dp,
    corner: Dp = 6.dp,
    circular: Boolean = false
) {
    val view = LocalView.current
    val shape = if (circular) RoundedCornerShape(99.dp) else RoundedCornerShape(corner)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(if (checked) checkedColor else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (checked) checkedColor else checkedColor.copy(alpha = 0.45f),
                shape = shape
            )
            .clickable {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Text(text = "✓", color = GpBackground)
        }
    }
}

fun openCustomTab(context: android.content.Context, url: String) {
    val intent = androidx.browser.customtabs.CustomTabsIntent.Builder()
        .setShowTitle(true)
        .build()
    intent.launchUrl(context, android.net.Uri.parse(url))
}
