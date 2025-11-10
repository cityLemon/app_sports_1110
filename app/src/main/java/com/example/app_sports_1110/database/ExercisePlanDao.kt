package com.example.app_sports_1110.database

import androidx.room.*
import com.example.app_sports_1110.model.ExercisePlan
import kotlinx.coroutines.flow.Flow

@Dao
interface ExercisePlanDao {
    
    @Insert
    suspend fun insertPlan(plan: ExercisePlan): Long
    
    @Update
    suspend fun updatePlan(plan: ExercisePlan)
    
    @Delete
    suspend fun deletePlan(plan: ExercisePlan)
    
    @Query("SELECT * FROM exercise_plans WHERE userId = :userId AND isActive = 1")
    fun getActivePlansByUser(userId: Int): Flow<List<ExercisePlan>>
    
    @Query("SELECT * FROM exercise_plans WHERE userId = :userId")
    fun getAllPlansByUser(userId: Int): Flow<List<ExercisePlan>>
    
    @Query("SELECT * FROM exercise_plans WHERE userId = :userId AND workoutType = :workoutType AND isActive = 1")
    fun getPlansByType(userId: Int, workoutType: String): Flow<List<ExercisePlan>>
    
    @Query("SELECT * FROM exercise_plans WHERE userId = :userId AND difficulty = :difficulty AND isActive = 1")
    fun getPlansByDifficulty(userId: Int, difficulty: String): Flow<List<ExercisePlan>>
    
    @Query("UPDATE exercise_plans SET isActive = 0 WHERE id = :planId")
    suspend fun deactivatePlan(planId: Int)
}