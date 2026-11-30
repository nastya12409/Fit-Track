package com.example.fitnesstracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    // Усі тренування, новіші першими; Flow сам оновить екран після змін
    @Query("SELECT * FROM workouts ORDER BY id DESC")
    fun getAll(): Flow<List<WorkoutEntry>>

    // Нове тренування (id згенерує Room)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WorkoutEntry)

    // Видалення тренування за id
    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun delete(id: Int)
}