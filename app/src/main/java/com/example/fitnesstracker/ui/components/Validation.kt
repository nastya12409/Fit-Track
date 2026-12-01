package com.example.fitnesstracker.ui.components

// Чиста перевірка числових полів — без залежностей від Android, щоб покрити тестами
enum class FieldError { REQUIRED, NOT_A_NUMBER, OUT_OF_RANGE }

// Допустимі діапазони полів
object Limits {
    val Calories = 0..5000
    val Macro = 0..500      // білки, жири, вуглеводи, г
    val Sugar = 0..500      // г
    val Water = 0..5000     // мл
    val Duration = 1..600   // хв
    val Weight = 20..300    // кг
    val Waist = 40..200     // см
    val Hips = 50..200      // см
}

// null = помилки немає. Необов'язкове порожнє поле вважається коректним
fun validateInt(input: String, range: IntRange, required: Boolean = false): FieldError? {
    if (input.isBlank()) return if (required) FieldError.REQUIRED else null
    val value = input.toIntOrNull() ?: return FieldError.NOT_A_NUMBER
    return if (value in range) null else FieldError.OUT_OF_RANGE
}

// Лише звичайний десятковий запис: toDoubleOrNull пропускає також «NaN», «75d» чи «1e2»
private val DecimalPattern = Regex("""-?\d+(\.\d*)?""")

// Кома з української клавіатури стає крапкою, яку розуміє ViewModel
fun normalizeDecimal(input: String): String = input.trim().replace(',', '.')

// Дробове поле тут завжди обов'язкове
fun validateDecimal(input: String, range: IntRange): FieldError? {
    if (input.isBlank()) return FieldError.REQUIRED
    if (!DecimalPattern.matches(input)) return FieldError.NOT_A_NUMBER
    val value = input.toDouble()
    return if (value >= range.first && value <= range.last) null else FieldError.OUT_OF_RANGE
}
