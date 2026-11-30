package com.example.fitnesstracker.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


// одна звичка має багато щоденних відміток

// Таблиця «Звички»: один рядок = одна звичка
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String // назва, напр. «Біг вранці»
)

// Таблиця «Відмітки»: звичка, відмічена в певний день.

@Entity(
    tableName = "habit_marks",
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("habitId"),
        Index(value = ["habitId", "date"], unique = true)
    ]
)
data class HabitMark(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val habitId: Int, // яка звичка
    val date: String  //який день, напр. «25.11.2026»
)