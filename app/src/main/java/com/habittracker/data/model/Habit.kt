package com.habittracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val frequency: String, // daily, weekly, monthly
    val category: String, // health, productivity, personal, etc.
    val pointValue: Int, // points earned per completion
    val targetDays: Int, // goal number of days to maintain habit
    val color: String, // hex color for UI representation
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val streak: Int = 0, // current streak
    val bestStreak: Int = 0 // best streak achieved
)
