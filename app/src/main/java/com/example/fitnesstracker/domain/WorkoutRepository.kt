package com.example.fitnesstracker.domain

import com.example.fitnesstracker.data.local.WorkoutEntry
import kotlinx.coroutines.flow.Flow


interface WorkoutRepository {
    // Усі тренування (новіші першими); Flow сам оновить екран після змін
    fun observeAll(): Flow<List<WorkoutEntry>>

    // Додати тренування
    suspend fun add(entry: WorkoutEntry)

    // Видалити тренування за id
    suspend fun delete(id: Int)
}