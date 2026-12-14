package com.example.fitnesstracker.data.local

import com.example.fitnesstracker.WorkoutType
import androidx.room.Entity
import androidx.room.PrimaryKey

// Таблиця «Тренування»: один рядок = одне тренування
@Entity(tableName = "workouts")
data class WorkoutEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // ключ дня, напр. «25.11.2026»
    val type: String, // ключ типу (WorkoutType.name)
    val durationMinutes: Int,// тривалість, хв
    val notes: String  // нотатки (може бути порожнім)
)