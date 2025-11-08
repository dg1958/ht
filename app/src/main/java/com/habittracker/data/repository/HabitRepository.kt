package com.habittracker.data.repository

import androidx.lifecycle.LiveData
import com.habittracker.data.dao.*
import com.habittracker.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HabitRepository(
    private val habitDao: HabitDao,
    private val habitLogDao: HabitLogDao,
    private val reflectionDao: ReflectionDao,
    private val scoreDao: ScoreDao
) {
    // Habit operations
    val allActiveHabits: LiveData<List<Habit>> = habitDao.getAllActiveHabits()
    val allHabits: LiveData<List<Habit>> = habitDao.getAllHabits()

    fun getHabitById(habitId: Long): LiveData<Habit> = habitDao.getHabitById(habitId)
    fun getHabitWithLogs(habitId: Long): LiveData<HabitWithLogs> = habitDao.getHabitWithLogs(habitId)

    suspend fun insertHabit(habit: Habit): Long = withContext(Dispatchers.IO) {
        habitDao.insert(habit)
    }

    suspend fun updateHabit(habit: Habit) = withContext(Dispatchers.IO) {
        habitDao.update(habit)
    }

    suspend fun deleteHabit(habit: Habit) = withContext(Dispatchers.IO) {
        habitDao.delete(habit)
    }

    suspend fun updateStreak(habitId: Long, streak: Int, bestStreak: Int) = withContext(Dispatchers.IO) {
        habitDao.updateStreak(habitId, streak, bestStreak)
    }

    // HabitLog operations
    fun getLogsForHabit(habitId: Long): LiveData<List<HabitLog>> = habitLogDao.getLogsForHabit(habitId)

    suspend fun insertHabitLog(log: HabitLog): Long = withContext(Dispatchers.IO) {
        habitLogDao.insert(log)
    }

    suspend fun deleteHabitLog(log: HabitLog) = withContext(Dispatchers.IO) {
        habitLogDao.delete(log)
    }

    // Reflection operations
    val allReflections: LiveData<List<Reflection>> = reflectionDao.getAllReflections()

    fun getReflectionsForHabit(habitId: Long): LiveData<List<Reflection>> =
        reflectionDao.getReflectionsForHabit(habitId)

    suspend fun insertReflection(reflection: Reflection): Long = withContext(Dispatchers.IO) {
        reflectionDao.insert(reflection)
    }

    suspend fun deleteReflection(reflection: Reflection) = withContext(Dispatchers.IO) {
        reflectionDao.delete(reflection)
    }

    // Score operations
    val allScores: LiveData<List<Score>> = scoreDao.getAllScores()
    val totalAllTimePoints: LiveData<Int> = scoreDao.getTotalAllTimePoints()
    val currentLevel: LiveData<Int> = scoreDao.getCurrentLevel()

    fun getScoresInRange(startDate: Long, endDate: Long): LiveData<List<Score>> =
        scoreDao.getScoresInRange(startDate, endDate)

    suspend fun getScoresInRangeSync(startDate: Long, endDate: Long): List<Score> =
        withContext(Dispatchers.IO) {
            scoreDao.getScoresInRangeSync(startDate, endDate)
        }

    suspend fun insertScore(score: Score): Long = withContext(Dispatchers.IO) {
        scoreDao.insert(score)
    }

    suspend fun updateScore(score: Score) = withContext(Dispatchers.IO) {
        scoreDao.update(score)
    }

    suspend fun getTotalPointsInRange(startDate: Long, endDate: Long): Int =
        withContext(Dispatchers.IO) {
            habitLogDao.getTotalPointsInRange(startDate, endDate) ?: 0
        }

    suspend fun getScoreForDate(date: Long): Score? = withContext(Dispatchers.IO) {
        scoreDao.getScoreForDate(date)
    }
}
