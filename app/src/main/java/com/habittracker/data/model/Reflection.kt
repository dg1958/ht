package com.habittracker.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reflections",
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId")]
)
data class Reflection(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val habitId: Long,
    val reflectionType: String, // "success" or "failure"
    val reflectionText: String,
    val whatWorked: String = "",
    val whatDidntWork: String = "",
    val lessonsLearned: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val mood: Int = 3 // 1-5 scale
)
