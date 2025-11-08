package com.habittracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.habittracker.data.database.HabitDatabase
import com.habittracker.data.model.Habit
import com.habittracker.data.model.HabitLog
import com.habittracker.data.model.HabitWithLogs
import com.habittracker.data.repository.HabitRepository
import com.habittracker.utils.ScoringSystem
import kotlinx.coroutines.launch

class HabitViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HabitRepository
    val allActiveHabits: LiveData<List<Habit>>
    val allHabits: LiveData<List<Habit>>

    init {
        val database = HabitDatabase.getDatabase(application)
        repository = HabitRepository(
            database.habitDao(),
            database.habitLogDao(),
            database.reflectionDao(),
            database.scoreDao()
        )
        allActiveHabits = repository.allActiveHabits
        allHabits = repository.allHabits
    }

    fun getHabitById(habitId: Long): LiveData<Habit> = repository.getHabitById(habitId)

    fun getHabitWithLogs(habitId: Long): LiveData<HabitWithLogs> = repository.getHabitWithLogs(habitId)

    fun insertHabit(habit: Habit) = viewModelScope.launch {
        repository.insertHabit(habit)
    }

    fun updateHabit(habit: Habit) = viewModelScope.launch {
        repository.updateHabit(habit)
    }

    fun deleteHabit(habit: Habit) = viewModelScope.launch {
        repository.deleteHabit(habit)
    }

    fun logHabitCompletion(habit: Habit, notes: String = "", difficulty: Int = 3) = viewModelScope.launch {
        // Get current logs to calculate streak
        val logs = repository.getLogsForHabit(habit.id).value ?: emptyList()
        val newStreak = ScoringSystem.calculateStreak(logs) + 1
        val newBestStreak = maxOf(newStreak, habit.bestStreak)

        // Calculate points with streak bonus
        val points = ScoringSystem.calculatePoints(habit, newStreak)

        // Create log entry
        val log = HabitLog(
            habitId = habit.id,
            pointsEarned = points,
            notes = notes,
            difficulty = difficulty
        )

        repository.insertHabitLog(log)

        // Update habit streak
        repository.updateStreak(habit.id, newStreak, newBestStreak)

        // Update daily score
        updateDailyScore(points)
    }

    private suspend fun updateDailyScore(points: Int) {
        val today = getDayStart(System.currentTimeMillis())
        val existingScore = repository.getScoreForDate(today)

        if (existingScore != null) {
            val updatedScore = existingScore.copy(
                totalPoints = existingScore.totalPoints + points,
                habitsCompleted = existingScore.habitsCompleted + 1,
                level = ScoringSystem.calculateLevel(existingScore.totalPoints + points)
            )
            repository.updateScore(updatedScore)
        } else {
            val newScore = com.habittracker.data.model.Score(
                date = today,
                totalPoints = points,
                habitsCompleted = 1,
                level = ScoringSystem.calculateLevel(points)
            )
            repository.insertScore(newScore)
        }
    }

    private fun getDayStart(timestamp: Long): Long {
        return timestamp - (timestamp % (24 * 60 * 60 * 1000))
    }
}
