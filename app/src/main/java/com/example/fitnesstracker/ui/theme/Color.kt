package com.example.fitnesstracker.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
// Фірмові акценти Fit-Track (збігаються з кольорами карток у Firestore)
val FitBlue = Color(0xFF5E73A9) // основний (КБЖУ)
val FitSlate = Color(0xFF6E7488) // Тренування / Заміри
val FitMauve = Color(0xFF8A6A89) // Звички
val FitLight = Color(0xFFE2E2E9) // Матеріали про спорт

// Трохи темніший відтінок - для градієнта карток на головному екрані
fun Color.darkened(factor: Float = 0.82f): Color =
    Color(
        red = red * factor,
        green = green * factor,
        blue = blue * factor,
        alpha = alpha
    )