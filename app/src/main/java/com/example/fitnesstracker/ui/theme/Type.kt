package com.example.fitnesstracker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.fitnesstracker.R

// Manrope — variable-шрифт: усі ваги беруться з одного файлу
@OptIn(ExperimentalTextApi::class)
private fun manrope(weight: FontWeight) = Font(
    resId = R.font.manrope,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

val Manrope = FontFamily(
    manrope(FontWeight.Normal),
    manrope(FontWeight.Medium),
    manrope(FontWeight.SemiBold),
    manrope(FontWeight.Bold),
    manrope(FontWeight.ExtraBold)
)

private fun style(
    size: TextUnit,
    weight: FontWeight,
    letterSpacing: TextUnit = 0.sp
) = TextStyle(
    fontFamily = Manrope,
    fontSize = size,
    fontWeight = weight,
    letterSpacing = letterSpacing
)

val Typography = Typography(
    // Велике число
    displayLarge = style(32.sp, FontWeight.ExtraBold, (-0.5).sp),
    displayMedium = style(32.sp, FontWeight.ExtraBold, (-0.5).sp),
    displaySmall = style(30.sp, FontWeight.ExtraBold, (-0.5).sp),
    // Заголовок екрана
    headlineLarge = style(28.sp, FontWeight.ExtraBold, (-0.5).sp),
    headlineMedium = style(26.sp, FontWeight.ExtraBold, (-0.5).sp),
    headlineSmall = style(22.sp, FontWeight.ExtraBold),
    // Заголовок секції
    titleLarge = style(18.sp, FontWeight.ExtraBold),
    titleMedium = style(16.sp, FontWeight.ExtraBold),
    // Назва рядка
    titleSmall = style(15.sp, FontWeight.Bold),
    // Текст
    bodyLarge = style(16.sp, FontWeight.SemiBold),
    bodyMedium = style(14.sp, FontWeight.Medium),
    // Підпис / мета
    bodySmall = style(12.sp, FontWeight.SemiBold),
    labelLarge = style(14.sp, FontWeight.Bold),
    labelMedium = style(13.sp, FontWeight.SemiBold),
    // Підпис вкладки
    labelSmall = style(11.sp, FontWeight.SemiBold)
)
