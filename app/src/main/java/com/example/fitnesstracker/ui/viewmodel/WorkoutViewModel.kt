package com.example.fitnesstracker.ui.viewmodel
import com.example.fitnesstracker.R
import com.example.fitnesstracker.WorkoutType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstracker.data.local.WorkoutEntry
import com.example.fitnesstracker.domain.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Сьогоднішня дата у форматі «25.11.2026» — ключ дня для записів
private fun today(): String =
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

// Стан екрана «Тренування»
data class WorkoutUiState(
    val date: String = today(),
    val entries: List<WorkoutEntry> = emptyList(), // новіші першими
    // Поля форми (рядки — бо це те, що ввів користувач)
    val type: WorkoutType = WorkoutType.GYM,
    val duration: String = "",
    val notes: String = "",
    // id рядка помилки з strings.xml або null
    val errorRes: Int? = null
) {
    // Статистика за весь час - рахується автоматично після кожної зміни списку
    val totalWorkouts: Int get() = entries.size
    val totalMinutes: Int get() = entries.sumOf { it.durationMinutes }
    val avgMinutes: Int get() =
        if (entries.isEmpty()) 0 else totalMinutes / entries.size
}

// «Мозок» екрана: форма + запис у Room + підписка на всі тренування
class WorkoutViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    init {
        // Підписка на тренування: додавання/видалення в Room

        viewModelScope.launch {
            repository.observeAll().collect { entries ->
                _uiState.value = _uiState.value.copy(entries = entries)
            }
        }
    }

    // Вибір типу тренування у формі
    fun onTypeChange(v: WorkoutType) {
        _uiState.value = _uiState.value.copy(type = v, errorRes = null)
    }

    // Оновлення полів форми (помилка зникає при наборі)
    fun onDurationChange(v: String) {
        _uiState.value = _uiState.value.copy(duration = v, errorRes = null)
    }
    fun onNotesChange(v: String) {
        _uiState.value = _uiState.value.copy(notes = v, errorRes = null)
    }

    // Додавання тренування з валідацією
    fun addWorkout() {
        val s = _uiState.value
        val duration = s.duration.toIntOrNull()
        if (duration == null || duration <= 0) {
            _uiState.value = s.copy(errorRes = R.string.workout_error_duration)
            return
        }
        viewModelScope.launch {
            repository.add(
                WorkoutEntry(
                    date = s.date,
                    type = s.type.name,
                    durationMinutes = duration,
                    notes = s.notes.trim()
                )
            )
            // Очищення форми після успішного додавання
            _uiState.value = _uiState.value.copy(
                duration = "", notes = "", errorRes = null
            )
        }
    }

    // Видалення тренування зі списку
    fun deleteWorkout(id: Int) {
        viewModelScope.launch { repository.delete(id) }
    }
}