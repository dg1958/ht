package com.habittracker.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.habittracker.data.model.Habit
import com.habittracker.data.model.HabitWithLogs

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllActiveHabits(): LiveData<List<Habit>>

    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun getAllHabits(): LiveData<List<Habit>>

    @Query("SELECT * FROM habits WHERE id = :habitId")
    fun getHabitById(habitId: Long): LiveData<Habit>

    @Query("SELECT * FROM habits WHERE id = :habitId")
    suspend fun getHabitByIdSync(habitId: Long): Habit?

    @Transaction
    @Query("SELECT * FROM habits WHERE id = :habitId")
    fun getHabitWithLogs(habitId: Long): LiveData<HabitWithLogs>

    @Query("SELECT * FROM habits WHERE category = :category AND isActive = 1")
    fun getHabitsByCategory(category: String): LiveData<List<Habit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(habit: Habit): Long

    @Update
    suspend fun update(habit: Habit)

    @Delete
    suspend fun delete(habit: Habit)

    @Query("UPDATE habits SET isActive = 0 WHERE id = :habitId")
    suspend fun deactivateHabit(habitId: Long)

    @Query("UPDATE habits SET streak = :streak, bestStreak = :bestStreak WHERE id = :habitId")
    suspend fun updateStreak(habitId: Long, streak: Int, bestStreak: Int)
}
