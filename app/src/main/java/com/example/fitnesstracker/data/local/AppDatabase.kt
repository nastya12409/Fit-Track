package com.example.fitnesstracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// додано таблиці habits і habit_marks (звички).
// Після оновлення кеш перествориться: розділи - з Firestore онлайн,
// статті - з вшитого списку
@Database(
    entities = [
        SectionEntity::class, FoodEntry::class, Article::class,
        Measurement::class, WorkoutEntry::class, Habit::class, HabitMark::class
    ],
    version = 6,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sectionDao(): SectionDao
    abstract fun foodEntryDao(): FoodEntryDao
    abstract fun articleDao(): ArticleDao
    abstract fun measurementDao(): MeasurementDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun habitDao(): HabitDao
}