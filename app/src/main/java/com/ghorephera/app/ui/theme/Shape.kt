package com.ghorephera.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val HeroCorner = 26.dp
val CardCorner = 18.dp
val CardCornerLarge = 20.dp
val RowCorner = 16.dp
val PillCorner = 99.dp
val ScreenHorizontalPadding = 22.dp
val BlockGap = 22.dp
val CardPadding = 17.dp

val GhorePheraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(RowCorner),
    medium = RoundedCornerShape(CardCorner),
    large = RoundedCornerShape(CardCornerLarge),
    extraLarge = RoundedCornerShape(HeroCorner)
)
