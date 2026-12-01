package com.example.fitnesstracker.ui

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

// Форматування лише для показу. Ключі днів у базі («dd.MM.yyyy») не змінюються
private val Ukrainian: Locale = Locale.forLanguageTag("uk")

// «Вівторок, 1 грудня»
fun formatLongDate(date: Date = Date()): String =
    SimpleDateFormat("EEEE, d MMMM", Ukrainian)
        .format(date)
        .replaceFirstChar { it.titlecase(Ukrainian) }

// Той самий формат ключа дня, що й у ViewModel
private fun keyFormat() = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

private fun formatKey(key: String, pattern: String): String {
    val date = keyFormat().parse(key) ?: return key
    return SimpleDateFormat(pattern, Ukrainian)
        .format(date)
        .replaceFirstChar { it.titlecase(Ukrainian) }
}

// Ключ дня «29.11.2026» → «29 листопада»
fun formatDayKey(key: String): String = formatKey(key, "d MMMM")

// → «Нд, 29 листопада»
fun formatShortDayKey(key: String): String = formatKey(key, "EEE, d MMMM")

// → «Нд»
fun formatWeekday(key: String): String = formatKey(key, "EEE")

// → «29»
fun dayOfMonth(key: String): String = formatKey(key, "d")

// Ключі останніх [count] днів до [todayKey] включно, від найдавнішого
fun lastDayKeys(todayKey: String, count: Int): List<String> {
    val format = keyFormat()
    val today = format.parse(todayKey) ?: Date()
    return (count - 1 downTo 0).map { daysAgo ->
        val calendar = Calendar.getInstance()
        calendar.time = today
        calendar.add(Calendar.DAY_OF_YEAR, -daysAgo)
        format.format(calendar.time)
    }
}

// 1240 → «1 240»
fun formatNumber(value: Int): String = String.format(Ukrainian, "%,d", value)

// 1200 мл → «1,2» (у літрах, без зайвих нулів)
fun formatLiters(ml: Int): String =
    DecimalFormat("0.##", DecimalFormatSymbols(Ukrainian)).format(ml / 1000.0)

// Українські форми множини. Вибираємо в коді, бо <plurals> залежить від мови пристрою
enum class PluralForm { ONE, FEW, MANY }

fun ukrainianPluralForm(count: Int): PluralForm = when {
    count % 10 == 1 && count % 100 != 11 -> PluralForm.ONE
    count % 10 in 2..4 && count % 100 !in 12..14 -> PluralForm.FEW
    else -> PluralForm.MANY
}

// Орієнтовний час читання: 180 слів за хвилину, мінімум 1 хв
fun readingMinutes(text: String): Int {
    val words = text.split(Regex("\\s+")).count { it.isNotBlank() }
    return ceil(words / 180.0).toInt().coerceAtLeast(1)
}
