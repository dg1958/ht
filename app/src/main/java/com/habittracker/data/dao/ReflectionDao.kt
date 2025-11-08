package com.habittracker.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.habittracker.data.model.Reflection

@Dao
interface ReflectionDao {
    @Query("SELECT * FROM reflections ORDER BY createdAt DESC")
    fun getAllReflections(): LiveData<List<Reflection>>

    @Query("SELECT * FROM reflections WHERE habitId = :habitId ORDER BY createdAt DESC")
    fun getReflectionsForHabit(habitId: Long): LiveData<List<Reflection>>

    @Query("SELECT * FROM reflections WHERE reflectionType = :type ORDER BY createdAt DESC")
    fun getReflectionsByType(type: String): LiveData<List<Reflection>>

    @Query("SELECT * FROM reflections WHERE id = :reflectionId")
    fun getReflectionById(reflectionId: Long): LiveData<Reflection>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reflection: Reflection): Long

    @Update
    suspend fun update(reflection: Reflection)

    @Delete
    suspend fun delete(reflection: Reflection)
}
