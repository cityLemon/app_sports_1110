package com.example.app_sports_1110.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import com.example.app_sports_1110.data.DatabaseProvider
import com.example.app_sports_1110.model.ExercisePlan
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class PlanState {
    object Idle : PlanState()
    object Loading : PlanState()
    data class Success(val message: String) : PlanState()
    data class Error(val message: String) : PlanState()
}

class ExercisePlanViewModel(
    private val context: Context,
    private val databaseProvider: DatabaseProvider
) : ViewModel() {
    
    private val _planState = MutableStateFlow<PlanState>(PlanState.Idle)
    val planState: StateFlow<PlanState> = _planState.asStateFlow()
    
    private val _plans = MutableStateFlow<List<ExercisePlan>>(emptyList())
    val plans: StateFlow<List<ExercisePlan>> = _plans.asStateFlow()
    
    private val _activePlans = MutableStateFlow<List<ExercisePlan>>(emptyList())
    val activePlans: StateFlow<List<ExercisePlan>> = _activePlans.asStateFlow()
    
    fun loadPlans(userId: Int) {
        viewModelScope.launch {
            try {
                databaseProvider.getDatabase(context).exercisePlanDao()
                    .getAllPlansByUser(userId)
                    .collect { plansList ->
                        _plans.value = plansList
                    }
            } catch (e: Exception) {
                _planState.value = PlanState.Error("加载计划失败: ${e.message}")
            }
        }
    }
    
    fun loadActivePlans(userId: Int) {
        viewModelScope.launch {
            try {
                databaseProvider.getDatabase(context).exercisePlanDao()
                    .getActivePlansByUser(userId)
                    .collect { plansList ->
                        _activePlans.value = plansList
                    }
            } catch (e: Exception) {
                _planState.value = PlanState.Error("加载活跃计划失败: ${e.message}")
            }
        }
    }
    
    fun addPlan(
        userId: Int,
        planName: String,
        workoutType: String,
        targetDuration: Int,
        targetDistance: Float,
        targetCalories: Int,
        frequency: String,
        difficulty: String,
        description: String
    ) {
        viewModelScope.launch {
            _planState.value = PlanState.Loading
            try {
                val plan = ExercisePlan(
                    userId = userId,
                    planName = planName,
                    workoutType = workoutType,
                    targetDuration = targetDuration,
                    targetDistance = targetDistance,
                    targetCalories = targetCalories,
                    frequency = frequency,
                    difficulty = difficulty,
                    description = description
                )
                
                databaseProvider.getDatabase(context).exercisePlanDao().insertPlan(plan)
                _planState.value = PlanState.Success("运动计划添加成功")
                loadPlans(userId)
                loadActivePlans(userId)
            } catch (e: Exception) {
                _planState.value = PlanState.Error("添加计划失败: ${e.message}")
            }
        }
    }
    
    fun updatePlan(plan: ExercisePlan) {
        viewModelScope.launch {
            _planState.value = PlanState.Loading
            try {
                databaseProvider.getDatabase(context).exercisePlanDao().updatePlan(plan)
                _planState.value = PlanState.Success("运动计划更新成功")
                loadPlans(plan.userId)
                loadActivePlans(plan.userId)
            } catch (e: Exception) {
                _planState.value = PlanState.Error("更新计划失败: ${e.message}")
            }
        }
    }
    
    fun deactivatePlan(planId: Int, userId: Int) {
        viewModelScope.launch {
            _planState.value = PlanState.Loading
            try {
                databaseProvider.getDatabase(context).exercisePlanDao().deactivatePlan(planId)
                _planState.value = PlanState.Success("运动计划已停用")
                loadPlans(userId)
                loadActivePlans(userId)
            } catch (e: Exception) {
                _planState.value = PlanState.Error("停用计划失败: ${e.message}")
            }
        }
    }
    
    fun clearState() {
        _planState.value = PlanState.Idle
    }
}

class ExercisePlanViewModelFactory(
    private val context: Context,
    private val databaseProvider: DatabaseProvider
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExercisePlanViewModel::class.java)) {
            return ExercisePlanViewModel(context, databaseProvider) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}