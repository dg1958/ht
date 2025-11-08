package com.habittracker.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scores",
    indices = [Index("date")]
)
data class Score(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long, // timestamp for the day
    val totalPoints: Int,
    val habitsCompleted: Int,
    val level: Int = 1, // gamification level based on total points
    val bonus: Int = 0 // bonus points from streaks, achievements, etc.
)
