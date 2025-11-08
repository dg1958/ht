package com.habittracker.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.habittracker.data.model.HabitLog

@Dao
interface HabitLogDao {
    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId ORDER BY completedAt DESC")
    fun getLogsForHabit(habitId: Long): LiveData<List<HabitLog>>

    @Query("SELECT * FROM habit_logs WHERE completedAt >= :startDate AND completedAt <= :endDate ORDER BY completedAt DESC")
    fun getLogsInDateRange(startDate: Long, endDate: Long): LiveData<List<HabitLog>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND completedAt >= :startDate AND completedAt <= :endDate")
    suspend fun getLogsForHabitInRange(habitId: Long, startDate: Long, endDate: Long): List<HabitLog>

    @Query("SELECT COUNT(*) FROM habit_logs WHERE habitId = :habitId")
    fun getTotalCompletionsForHabit(habitId: Long): LiveData<Int>

    @Query("SELECT SUM(pointsEarned) FROM habit_logs WHERE completedAt >= :startDate AND completedAt <= :endDate")
    suspend fun getTotalPointsInRange(startDate: Long, endDate: Long): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: HabitLog): Long

    @Update
    suspend fun update(log: HabitLog)

    @Delete
    suspend fun delete(log: HabitLog)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteLogsForHabit(habitId: Long)
}
