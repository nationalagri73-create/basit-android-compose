package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Geometric rounded corner system for BASIT components.
 */
val BasitShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

object BasitRadii {
    val Chip = RoundedCornerShape(50)
    val Button = RoundedCornerShape(14.dp)
    val Input = RoundedCornerShape(14.dp)
    val Card = RoundedCornerShape(18.dp)
    val Hero = RoundedCornerShape(22.dp)
    val DigitalCard = RoundedCornerShape(20.dp)
    val Badge = RoundedCornerShape(10.dp)
}
