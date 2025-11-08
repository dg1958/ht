package com.habittracker.utils

import com.habittracker.data.model.Habit
import com.habittracker.data.model.HabitLog
import java.util.concurrent.TimeUnit

object ScoringSystem {
    // Base point calculation
    fun calculatePoints(habit: Habit, streak: Int = 0): Int {
        var points = habit.pointValue

        // Streak bonus: +10% per consecutive day, capped at 100%
        val streakBonus = (streak * 0.1).coerceAtMost(1.0)
        points = (points * (1 + streakBonus)).toInt()

        return points
    }

    // Calculate level based on total points
    fun calculateLevel(totalPoints: Int): Int {
        return when {
            totalPoints < 100 -> 1
            totalPoints < 250 -> 2
            totalPoints < 500 -> 3
            totalPoints < 1000 -> 4
            totalPoints < 2000 -> 5
            totalPoints < 3500 -> 6
            totalPoints < 5000 -> 7
            totalPoints < 7500 -> 8
            totalPoints < 10000 -> 9
            else -> 10 + (totalPoints - 10000) / 2000
        }
    }

    // Get points needed for next level
    fun getPointsForNextLevel(currentLevel: Int): Int {
        return when (currentLevel) {
            1 -> 100
            2 -> 250
            3 -> 500
            4 -> 1000
            5 -> 2000
            6 -> 3500
            7 -> 5000
            8 -> 7500
            9 -> 10000
            else -> 10000 + ((currentLevel - 9) * 2000)
        }
    }

    // Calculate streak from logs
    fun calculateStreak(logs: List<HabitLog>): Int {
        if (logs.isEmpty()) return 0

        val sortedLogs = logs.sortedByDescending { it.completedAt }
        var streak = 0
        var currentDate = System.currentTimeMillis()

        // Start from today and go backwards
        for (log in sortedLogs) {
            val daysDiff = TimeUnit.MILLISECONDS.toDays(currentDate - log.completedAt)

            if (daysDiff <= 1) {
                streak++
                currentDate = log.completedAt
            } else {
                break
            }
        }

        return streak
    }

    // Check if habit was completed today
    fun isCompletedToday(logs: List<HabitLog>): Boolean {
        if (logs.isEmpty()) return false

        val today = getDayStart(System.currentTimeMillis())
        return logs.any { getDayStart(it.completedAt) == today }
    }

    // Get start of day timestamp
    private fun getDayStart(timestamp: Long): Long {
        val days = TimeUnit.MILLISECONDS.toDays(timestamp)
        return TimeUnit.DAYS.toMillis(days)
    }

    // Achievement system placeholder
    fun checkAchievements(totalPoints: Int, streak: Int, habitsCompleted: Int): List<String> {
        val achievements = mutableListOf<String>()

        if (streak >= 7) achievements.add("Week Warrior")
        if (streak >= 30) achievements.add("Month Master")
        if (streak >= 100) achievements.add("Century Streak")

        if (habitsCompleted >= 10) achievements.add("Getting Started")
        if (habitsCompleted >= 100) achievements.add("Century Club")
        if (habitsCompleted >= 1000) achievements.add("Habit Legend")

        if (totalPoints >= 1000) achievements.add("Point Pioneer")
        if (totalPoints >= 10000) achievements.add("Point Master")

        return achievements
    }
}
