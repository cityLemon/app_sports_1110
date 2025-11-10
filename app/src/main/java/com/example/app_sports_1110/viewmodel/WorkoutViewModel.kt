package com.example.app_sports_1110.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_sports_1110.data.DatabaseProvider
import com.example.app_sports_1110.model.WorkoutRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class WorkoutState {
    object Idle : WorkoutState()
    object Loading : WorkoutState()
    data class Success(val message: String) : WorkoutState()
    data class Error(val message: String) : WorkoutState()
}

class WorkoutViewModel(
    private val context: Context,
    private val databaseProvider: DatabaseProvider
) : ViewModel() {
    
    private val _workoutState = MutableStateFlow<WorkoutState>(WorkoutState.Idle)
    val workoutState: StateFlow<WorkoutState> = _workoutState.asStateFlow()
    
    private val _workouts = MutableStateFlow<List<WorkoutRecord>>(emptyList())
    val workouts: StateFlow<List<WorkoutRecord>> = _workouts.asStateFlow()
    
    private val _totalStats = MutableStateFlow(TotalStats(0, 0f, 0, 0, 0, 0, emptyMap()))
    val totalStats: StateFlow<TotalStats> = _totalStats.asStateFlow()
    
    fun addWorkout(
        userId: Int,
        workoutType: String,
        duration: Int,
        distance: Float?,
        calories: Int?,
        notes: String
    ) {
        viewModelScope.launch {
            _workoutState.value = WorkoutState.Loading
            try {
                val workout = WorkoutRecord(
                    userId = userId,
                    workoutType = workoutType,
                    duration = duration,
                    distance = distance ?: 0f,
                    calories = calories ?: 0,
                    notes = notes
                )
                
                databaseProvider.getDatabase(context).workoutDao().insertWorkout(workout)
                _workoutState.value = WorkoutState.Success("运动记录添加成功")
                loadWorkouts(userId)
            } catch (e: Exception) {
                _workoutState.value = WorkoutState.Error("添加失败: ${e.message}")
            }
        }
    }
    
    fun loadWorkouts(userId: Int) {
        viewModelScope.launch {
            try {
                val workoutDao = databaseProvider.getDatabase(context).workoutDao()
                workoutDao.getWorkoutsByUser(userId).collect { workouts ->
                    _workouts.value = workouts
                    updateTotalStats(userId)
                }
            } catch (e: Exception) {
                _workoutState.value = WorkoutState.Error("加载数据失败: ${e.message}")
            }
        }
    }
    
    private fun updateTotalStats(userId: Int) {
        viewModelScope.launch {
            try {
                val workoutDao = databaseProvider.getDatabase(context).workoutDao()
                val totalDuration = workoutDao.getTotalDuration(userId) ?: 0
                val totalDistance = workoutDao.getTotalDistance(userId) ?: 0f
                val totalCalories = workoutDao.getTotalCalories(userId) ?: 0
                val workoutCount = workoutDao.getWorkoutCount(userId) ?: 0
                
                val avgDuration = if (workoutCount > 0) totalDuration / workoutCount else 0
                val avgCalories = if (workoutCount > 0) totalCalories / workoutCount else 0
                
                // 获取运动类型统计
                val workoutTypes = workoutDao.getWorkoutTypesByUser(userId)
                val workoutTypeStats = workoutTypes.groupBy { it }.mapValues { it.value.size }
                
                _totalStats.value = TotalStats(
                    totalDuration, 
                    totalDistance, 
                    totalCalories,
                    workoutCount,
                    avgDuration,
                    avgCalories,
                    workoutTypeStats
                )
            } catch (e: Exception) {
                _workoutState.value = WorkoutState.Error("更新统计数据失败: ${e.message}")
            }
        }
    }
    
    fun clearState() {
        _workoutState.value = WorkoutState.Idle
    }
    
    fun deleteWorkout(workout: WorkoutRecord) {
        viewModelScope.launch {
            _workoutState.value = WorkoutState.Loading
            try {
                databaseProvider.getDatabase(context).workoutDao().deleteWorkout(workout)
                _workoutState.value = WorkoutState.Success("运动记录删除成功")
                loadWorkouts(workout.userId)
            } catch (e: Exception) {
                _workoutState.value = WorkoutState.Error("删除失败: ${e.message}")
            }
        }
    }
}

data class TotalStats(
    val totalDuration: Int,
    val totalDistance: Float,
    val totalCalories: Int,
    val workoutCount: Int,
    val avgDuration: Int,
    val avgCalories: Int,
    val workoutTypeStats: Map<String, Int>
)