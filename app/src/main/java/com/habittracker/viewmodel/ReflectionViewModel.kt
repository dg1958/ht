package com.habittracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.habittracker.data.database.HabitDatabase
import com.habittracker.data.model.Reflection
import com.habittracker.data.repository.HabitRepository
import kotlinx.coroutines.launch

class ReflectionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HabitRepository
    val allReflections: LiveData<List<Reflection>>

    init {
        val database = HabitDatabase.getDatabase(application)
        repository = HabitRepository(
            database.habitDao(),
            database.habitLogDao(),
            database.reflectionDao(),
            database.scoreDao()
        )
        allReflections = repository.allReflections
    }

    fun getReflectionsForHabit(habitId: Long): LiveData<List<Reflection>> {
        return repository.getReflectionsForHabit(habitId)
    }

    fun insertReflection(reflection: Reflection) = viewModelScope.launch {
        repository.insertReflection(reflection)
    }

    fun deleteReflection(reflection: Reflection) = viewModelScope.launch {
        repository.deleteReflection(reflection)
    }
}
