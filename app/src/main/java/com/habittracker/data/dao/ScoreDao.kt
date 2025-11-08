package com.habittracker.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.habittracker.data.model.Score

@Dao
interface ScoreDao {
    @Query("SELECT * FROM scores ORDER BY date DESC")
    fun getAllScores(): LiveData<List<Score>>

    @Query("SELECT * FROM scores WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    fun getScoresInRange(startDate: Long, endDate: Long): LiveData<List<Score>>

    @Query("SELECT * FROM scores WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getScoresInRangeSync(startDate: Long, endDate: Long): List<Score>

    @Query("SELECT * FROM scores WHERE date = :date LIMIT 1")
    suspend fun getScoreForDate(date: Long): Score?

    @Query("SELECT SUM(totalPoints) FROM scores")
    fun getTotalAllTimePoints(): LiveData<Int>

    @Query("SELECT MAX(level) FROM scores")
    fun getCurrentLevel(): LiveData<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(score: Score): Long

    @Update
    suspend fun update(score: Score)

    @Delete
    suspend fun delete(score: Score)
}
