package com.example.fitnesstracker.ui.viewmodel
import com.example.fitnesstracker.R
import com.example.fitnesstracker.data.local.Habit
import com.example.fitnesstracker.data.local.HabitMark
import com.example.fitnesstracker.domain.HabitRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Сьогоднішня дата у форматі «25.11.2026» - ключ дня для відміток
private fun today(): String =
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

// Дата
private fun daysAgo(days: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -days)
    return SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(cal.time)
}

// Стан екрана «Звички»
data class HabitsUiState(
    val date: String = today(),
    val habits: List<Habit> = emptyList(),
    val marks: List<HabitMark> = emptyList(),
    // Поля форми
    val newName: String = "",
    // id рядка помилки з strings.xml або null
    val errorRes: Int? = null
) {
    // Дати відміток певної звички
    private fun datesOf(habitId: Int): Set<String> =
        marks.asSequence()
            .filter { it.habitId == habitId }
            .map { it.date }
            .toSet()

    // Чи відмічена звичка сьогодні
    fun isDoneToday(habitId: Int): Boolean =
        datesOf(habitId).contains(date)

    // Скільки разів відмічена взагалі
    fun doneCount(habitId: Int): Int =
        marks.count { it.habitId == habitId }

    // скільки днів поспіль
    fun streak(habitId: Int): Int {
        val dates = datesOf(habitId)
        var offset = if (dates.contains(date)) 0 else 1
        var count = 0
        while (dates.contains(daysAgo(offset))) {
            count++
            offset++
        }
        return count
    }

    // Скільки звичок відмічено сьогодні
    val doneToday: Int get() = habits.count { isDoneToday(it.id) }
}

// «Мозок» екрана: форма + відмітки + підписка на звички й відмітки
class HabitViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitsUiState())
    val uiState: StateFlow<HabitsUiState> = _uiState.asStateFlow()

    init {
        // Дві паралельні підписки: зміни в Room самотужки оновлять екран
        viewModelScope.launch {
            repository.observeHabits().collect { habits ->
                _uiState.value = _uiState.value.copy(habits = habits)
            }
        }
        viewModelScope.launch {
            repository.observeMarks().collect { marks ->
                _uiState.value = _uiState.value.copy(marks = marks)
            }
        }
    }

    // Оновлення поля форми (помилка зникає при наборі)
    fun onNameChange(v: String) {
        _uiState.value = _uiState.value.copy(newName = v, errorRes = null)
    }

    // Додавання звички з валідацією
    fun addHabit() {
        val s = _uiState.value
        if (s.newName.isBlank()) {
            _uiState.value = s.copy(errorRes = R.string.habits_error_name)
            return
        }
        viewModelScope.launch {
            repository.add(Habit(name = s.newName.trim()))
            // Очищення форми після успішного додавання
            _uiState.value = _uiState.value.copy(newName = "", errorRes = null)
        }
    }

    // Поставити/зняти відмітку «зроблено сьогодні»
    fun toggleDone(habitId: Int) {
        val s = _uiState.value
        val done = !s.isDoneToday(habitId)
        viewModelScope.launch { repository.setDone(habitId, s.date, done) }
    }

    // Видалення звички
    fun deleteHabit(id: Int) {
        viewModelScope.launch { repository.delete(id) }
    }
}