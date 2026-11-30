package com.example.fitnesstracker.domain

import com.example.fitnesstracker.data.local.Habit
import com.example.fitnesstracker.data.local.HabitMark
import kotlinx.coroutines.flow.Flow

// Звички: тільки локальні дані (Room), без мережі.
// Дві таблиці: звички + щоденні відмітки (зв'язок один-до-багатьох)
interface HabitRepository {
    // Усі звички; Flow сам оновить екран після змін
    fun observeHabits(): Flow<List<Habit>>

    // Усі відмітки - для статистики
    fun observeMarks(): Flow<List<HabitMark>>

    // Додати звичку
    suspend fun add(habit: Habit)

    // Видалити звичку (разом з відмітками)
    suspend fun delete(id: Int)

    // Поставити/зняти відмітку «зроблено» за день
    suspend fun setDone(habitId: Int, date: String, done: Boolean)
}