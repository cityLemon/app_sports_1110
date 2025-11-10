package com.example.app_sports_1110.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import com.example.app_sports_1110.data.DatabaseProvider
import com.example.app_sports_1110.model.ExerciseGoal
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class GoalState {
    object Idle : GoalState()
    object Loading : GoalState()
    data class Success(val message: String) : GoalState()
    data class Error(val message: String) : GoalState()
}

class ExerciseGoalViewModel(
    private val context: Context,
    private val databaseProvider: DatabaseProvider
) : ViewModel() {
    
    private val _goalState = MutableStateFlow<GoalState>(GoalState.Idle)
    val goalState: StateFlow<GoalState> = _goalState.asStateFlow()
    
    private val _goals = MutableStateFlow<List<ExerciseGoal>>(emptyList())
    val goals: StateFlow<List<ExerciseGoal>> = _goals.asStateFlow()
    
    private val _activeGoals = MutableStateFlow<List<ExerciseGoal>>(emptyList())
    val activeGoals: StateFlow<List<ExerciseGoal>> = _activeGoals.asStateFlow()
    
    fun loadGoals(userId: Int) {
        viewModelScope.launch {
            try {
                databaseProvider.getDatabase(context).exerciseGoalDao()
                    .getAllGoalsByUser(userId)
                    .collect { goalsList ->
                        _goals.value = goalsList
                    }
            } catch (e: Exception) {
                _goalState.value = GoalState.Error("加载目标失败: ${e.message}")
            }
        }
    }
    
    fun loadActiveGoals(userId: Int) {
        viewModelScope.launch {
            try {
                databaseProvider.getDatabase(context).exerciseGoalDao()
                    .getActiveGoalsByUser(userId)
                    .collect { goalsList ->
                        _activeGoals.value = goalsList
                    }
            } catch (e: Exception) {
                _goalState.value = GoalState.Error("加载活跃目标失败: ${e.message}")
            }
        }
    }
    
    fun addGoal(
        userId: Int,
        goalType: String,
        targetDuration: Int,
        targetDistance: Float,
        targetCalories: Int
    ) {
        viewModelScope.launch {
            _goalState.value = GoalState.Loading
            try {
                val goal = ExerciseGoal(
                    userId = userId,
                    goalType = goalType,
                    targetDuration = targetDuration,
                    targetDistance = targetDistance,
                    targetCalories = targetCalories
                )
                
                databaseProvider.getDatabase(context).exerciseGoalDao().insertGoal(goal)
                _goalState.value = GoalState.Success("运动目标添加成功")
                loadGoals(userId)
                loadActiveGoals(userId)
            } catch (e: Exception) {
                _goalState.value = GoalState.Error("添加目标失败: ${e.message}")
            }
        }
    }
    
    fun updateGoal(goal: ExerciseGoal) {
        viewModelScope.launch {
            _goalState.value = GoalState.Loading
            try {
                databaseProvider.getDatabase(context).exerciseGoalDao().updateGoal(goal)
                _goalState.value = GoalState.Success("运动目标更新成功")
                loadGoals(goal.userId)
                loadActiveGoals(goal.userId)
            } catch (e: Exception) {
                _goalState.value = GoalState.Error("更新目标失败: ${e.message}")
            }
        }
    }
    
    fun deactivateGoal(goalId: Int, userId: Int) {
        viewModelScope.launch {
            _goalState.value = GoalState.Loading
            try {
                databaseProvider.getDatabase(context).exerciseGoalDao().deactivateGoal(goalId)
                _goalState.value = GoalState.Success("运动目标已停用")
                loadGoals(userId)
                loadActiveGoals(userId)
            } catch (e: Exception) {
                _goalState.value = GoalState.Error("停用目标失败: ${e.message}")
            }
        }
    }
    
    fun clearState() {
        _goalState.value = GoalState.Idle
    }
}

class ExerciseGoalViewModelFactory(
    private val context: Context,
    private val databaseProvider: DatabaseProvider
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExerciseGoalViewModel::class.java)) {
            return ExerciseGoalViewModel(context, databaseProvider) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}