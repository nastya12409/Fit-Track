package com.example.fitnesstracker.ui.viewmodel
import com.example.fitnesstracker.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstracker.data.local.FoodEntry
import com.example.fitnesstracker.domain.FoodRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Сьогоднішня дата у форматі «25.11.2026» — ключ дня для записів
private fun today(): String =
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

// Сусідній день у тому самому форматі
private fun shiftDay(date: String, days: Int): String {
    val format = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    val calendar = Calendar.getInstance()
    calendar.time = format.parse(date) ?: Date()
    calendar.add(Calendar.DAY_OF_YEAR, days)
    return format.format(calendar.time)
}

// Порція води для швидкої кнопки
const val WATER_PORTION_ML = 250

// Стан екрана «Щоденник харчування»
data class FoodUiState(
    val date: String = today(),
    val entries: List<FoodEntry> = emptyList(),
    // Поля форми (рядки — бо це те, що ввів користувач)
    val name: String = "",
    val calories: String = "",
    val proteins: String = "",
    val fats: String = "",
    val carbs: String = "",
    val water: String = "",
    val sugar: String = "",
    // id рядка помилки з strings.xml або null
    val errorRes: Int? = null
) {
    // Ітого за день — рахується автоматично після кожної зміни списку
    val totalCalories: Int get() = entries.sumOf { it.calories }
    val totalProteins: Int get() = entries.sumOf { it.proteins }
    val totalFats: Int get() = entries.sumOf { it.fats }
    val totalCarbs: Int get() = entries.sumOf { it.carbs }
    val totalWater: Int get() = entries.sumOf { it.water }
    val totalSugar: Int get() = entries.sumOf { it.sugar }

    val isToday: Boolean get() = date == today()
    val isYesterday: Boolean get() = date == shiftDay(today(), -1)
}

//  форма + запис у Room + підписка на записи дня
class FoodViewModel(
    private val repository: FoodRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodUiState())
    val uiState: StateFlow<FoodUiState> = _uiState.asStateFlow()

    // Підписка на записи вибраного дня; одночасно активна лише одна
    private var entriesJob: Job? = null

    init {
        observeEntries(_uiState.value.date)
    }

    // Додавання/видалення в Room самотужки оновить екран
    private fun observeEntries(date: String) {
        entriesJob?.cancel()
        entriesJob = viewModelScope.launch {
            repository.observeByDate(date).collect { entries ->
                _uiState.value = _uiState.value.copy(entries = entries)
            }
        }
    }

    // Перемикання дня
    fun previousDay() = showDay(shiftDay(_uiState.value.date, -1))

    fun nextDay() {
        // Далі за сьогодні не гортаємо
        if (!_uiState.value.isToday) showDay(shiftDay(_uiState.value.date, 1))
    }

    private fun showDay(date: String) {
        if (date == _uiState.value.date) return
        // Старі записи прибираємо одразу, щоб не показати їх під новою датою
        _uiState.value = _uiState.value.copy(date = date, entries = emptyList(), errorRes = null)
        observeEntries(date)
    }

    // Швидке додавання порції води: окремий запис без калорій, форму не чіпає
    fun addWater(name: String) {
        val date = _uiState.value.date
        viewModelScope.launch {
            repository.add(
                FoodEntry(
                    date = date, name = name,
                    calories = 0, proteins = 0, fats = 0, carbs = 0,
                    water = WATER_PORTION_ML, sugar = 0
                )
            )
        }
    }

    // Оновлення полів форми (помилка зникає при наборі)
    fun onNameChange(v: String) {
        _uiState.value = _uiState.value.copy(name = v, errorRes = null)
    }
    fun onCaloriesChange(v: String) {
        _uiState.value = _uiState.value.copy(calories = v, errorRes = null)
    }
    fun onProteinsChange(v: String) {
        _uiState.value = _uiState.value.copy(proteins = v, errorRes = null)
    }
    fun onFatsChange(v: String) {
        _uiState.value = _uiState.value.copy(fats = v, errorRes = null)
    }
    fun onCarbsChange(v: String) {
        _uiState.value = _uiState.value.copy(carbs = v, errorRes = null)
    }
    fun onWaterChange(v: String) {
        _uiState.value = _uiState.value.copy(water = v, errorRes = null)
    }
    fun onSugarChange(v: String) {
        _uiState.value = _uiState.value.copy(sugar = v, errorRes = null)
    }

    // Додавання запису з валідацією
    fun addEntry() {
        val s = _uiState.value
        if (s.name.isBlank()) {
            _uiState.value = s.copy(errorRes = R.string.food_error_name)
            return
        }
        val calories = s.calories.toIntOrNull()
        if (calories == null) {
            _uiState.value = s.copy(errorRes = R.string.food_error_calories)
            return
        }
        viewModelScope.launch {
            repository.add(
                FoodEntry(
                    date = s.date,
                    name = s.name.trim(),
                    calories = calories,
                    proteins = s.proteins.toIntOrNull() ?: 0,
                    fats = s.fats.toIntOrNull() ?: 0,
                    carbs = s.carbs.toIntOrNull() ?: 0,
                    water = s.water.toIntOrNull() ?: 0,
                    sugar = s.sugar.toIntOrNull() ?: 0
                )
            )
            // Очищення форми після успішного додавання
            _uiState.value = _uiState.value.copy(
                name = "", calories = "", proteins = "", fats = "",
                carbs = "", water = "", sugar = "", errorRes = null
            )
        }
    }

    // Видалення запису зі списку
    fun deleteEntry(id: Int) {
        viewModelScope.launch { repository.delete(id) }
    }
}