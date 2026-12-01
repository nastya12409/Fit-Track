package com.example.fitnesstracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    // Усі звички; Flow сам оновить екран після змін
    @Query("SELECT * FROM habits ORDER BY id")
    fun observeHabits(): Flow<List<Habit>>

    // Усі відмітки - для стрика й статистики
    @Query("SELECT * FROM habit_marks")
    fun observeMarks(): Flow<List<HabitMark>>

    // Нова звичка (id згенерує Room)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit)

    // Видалення звички
    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Int)

    // Відмітка за день
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMark(mark: HabitMark)

    // Зняти відмітку: видаляємо рядок цієї звички за цей день
    @Query("DELETE FROM habit_marks WHERE habitId = :habitId AND date = :date")
    suspend fun deleteMark(habitId: Int, date: String)
}