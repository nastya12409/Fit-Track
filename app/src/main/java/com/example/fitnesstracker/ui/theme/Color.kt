package com.example.fitnesstracker.ui.theme

import androidx.compose.ui.graphics.Color

// Дизайн-токени з fit-track-redesign/DESIGN_HANDOFF.md
object FitColors {
    val Background = Color(0xFFF6F7FB)        // фон екранів
    val Surface = Color(0xFFFFFFFF)           // картки, nav bar, bottom sheet
    val OnSurface = Color(0xFF14151A)         // основний текст
    val OnSurfaceVariant = Color(0xFF5B6070)  // вторинний текст
    val Primary = Color(0xFF4338CA)           // єдиний акцент
    val PrimaryContainer = Color(0xFFE8E9FF)  // індикатор вкладки, м'які кнопки
    val Outline = Color(0xFFE4E6EE)           // рамки чіпів і карток
    val OutlineStrong = Color(0xFFC4C7D4)     // рамки полів, пунктир
    val Track = Color(0xFFEEEFF4)             // роздільники, фон прогрес-барів
    val SurfaceMuted = Color(0xFFF1F2F6)      // фон сегментів і кнопки «Закрити»
    val SheetHandle = Color(0xFFD4D6E0)
    val Scrim = Color(0xFF14151A)             // прозорість 50% задається на місці

    // Кольори лише для категорій
    val Water = Color(0xFF1D4ED8)
    val WaterContainer = Color(0xFFE6F1FB)
    val Fat = Color(0xFFC2410C)               // жири та серія звички
    val FatContainer = Color(0xFFFFF0E6)
    val Carbs = Color(0xFF0F766E)
    val Success = Color(0xFF15803D)
    val SuccessContainer = Color(0xFFE7F6EC)
    val Recovery = Color(0xFF7E22CE)
    val RecoveryContainer = Color(0xFFF1EAFE)

    // Виділена стаття
    val FeaturedBackground = Color(0xFF2E2A6B)
    val FeaturedIcon = Color(0xFFC7C4FF)

    val Error = Color(0xFFB3261E)
    val ErrorContainer = Color(0xFFFDECEA)
    val OnErrorContainer = Color(0xFF8C1D18)
}
