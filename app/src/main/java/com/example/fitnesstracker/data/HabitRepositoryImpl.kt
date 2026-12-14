package com.example.fitnesstracker.data

import com.example.fitnesstracker.data.local.Habit
import com.example.fitnesstracker.data.local.HabitDao
import com.example.fitnesstracker.data.local.HabitMark
import com.example.fitnesstracker.domain.HabitRepository
import kotlinx.coroutines.flow.Flow

// Реалізація працює тільки з Room: звички нікуди не синхронізуємо
class HabitRepositoryImpl(
    private val dao: HabitDao
) : HabitRepository {

    override fun observeHabits(): Flow<List<Habit>> = dao.observeHabits()

    override fun observeMarks(): Flow<List<HabitMark>> = dao.observeMarks()

    override suspend fun add(habit: Habit) = dao.insertHabit(habit)

    override suspend fun delete(id: Int) = dao.deleteHabit(id)

    override suspend fun setDone(habitId: Int, date: String, done: Boolean) {
        if (done) {
            dao.insertMark(HabitMark(habitId = habitId, date = date))
        } else {
            dao.deleteMark(habitId, date)
        }
    }
}