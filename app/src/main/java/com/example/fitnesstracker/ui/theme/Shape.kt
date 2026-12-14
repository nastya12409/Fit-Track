package com.example.fitnesstracker.ui.theme

import com.example.fitnesstracker.ui.components.SaveButton
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),     // поля та кнопки
    large = RoundedCornerShape(16.dp),      // звичайні картки
    extraLarge = RoundedCornerShape(20.dp)  // великі картки
)

object FitShapes {
    val Fab = RoundedCornerShape(18.dp)
    val Chip = RoundedCornerShape(18.dp)    // pill
    val Sheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val SaveButton = RoundedCornerShape(16.dp)
}
