package com.habittracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.habittracker.data.database.HabitDatabase
import com.habittracker.data.model.Score
import com.habittracker.data.repository.HabitRepository
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class StatsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HabitRepository
    val allScores: LiveData<List<Score>>
    val totalAllTimePoints: LiveData<Int>
    val currentLevel: LiveData<Int>

    private val _weeklyScores = MutableLiveData<List<Score>>()
    val weeklyScores: LiveData<List<Score>> = _weeklyScores

    private val _monthlyScores = MutableLiveData<List<Score>>()
    val monthlyScores: LiveData<List<Score>> = _monthlyScores

    init {
        val database = HabitDatabase.getDatabase(application)
        repository = HabitRepository(
            database.habitDao(),
            database.habitLogDao(),
            database.reflectionDao(),
            database.scoreDao()
        )
        allScores = repository.allScores
        totalAllTimePoints = repository.totalAllTimePoints
        currentLevel = repository.currentLevel
    }

    fun loadWeeklyStats() = viewModelScope.launch {
        val endDate = System.currentTimeMillis()
        val startDate = endDate - TimeUnit.DAYS.toMillis(7)
        val scores = repository.getScoresInRangeSync(startDate, endDate)
        _weeklyScores.postValue(scores)
    }

    fun loadMonthlyStats() = viewModelScope.launch {
        val endDate = System.currentTimeMillis()
        val startDate = endDate - TimeUnit.DAYS.toMillis(30)
        val scores = repository.getScoresInRangeSync(startDate, endDate)
        _monthlyScores.postValue(scores)
    }

    fun getScoresInRange(startDate: Long, endDate: Long): LiveData<List<Score>> {
        return repository.getScoresInRange(startDate, endDate)
    }
}
