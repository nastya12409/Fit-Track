package com.example.fitnesstracker.ui

import com.example.fitnesstracker.data.local.Measurement
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

// Періоди графіка ваги
enum class Period(val days: Int) { WEEK(7), MONTH(30), YEAR(365) }

// Заміри за період у хронологічному порядку. На вході — новіші першими, як віддає репозиторій
fun measurementsIn(
    entries: List<Measurement>,
    todayKey: String,
    period: Period
): List<Measurement> {
    val days = lastDayKeys(todayKey, period.days).toSet()
    return entries.asReversed().filter { it.date in days }
}

// Зміна від першого до останнього заміру; null, якщо порівнювати нема з чим
fun changeOver(points: List<Measurement>, value: (Measurement) -> Double): Double? =
    if (points.size < 2) null else value(points.last()) - value(points.first())

// 93.4 → «93,4», 92.0 → «92»
fun formatMeasure(value: Double): String =
    DecimalFormat("0.##", DecimalFormatSymbols(Locale.forLanguageTag("uk"))).format(value)
