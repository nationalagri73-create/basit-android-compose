package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object NutqRadii {
    val Hero = RoundedCornerShape(24.dp)
    val Card = RoundedCornerShape(20.dp)
    val InnerCard = RoundedCornerShape(14.dp)
    val Button = RoundedCornerShape(14.dp)
    val Chip = RoundedCornerShape(999.dp)
    val Badge = RoundedCornerShape(10.dp)
    val Input = RoundedCornerShape(16.dp)
}

val NutqShapes = Shapes(
    extraSmall = NutqRadii.Badge,
    small = NutqRadii.InnerCard,
    medium = NutqRadii.Card,
    large = NutqRadii.Hero,
    extraLarge = NutqRadii.Hero,
)
