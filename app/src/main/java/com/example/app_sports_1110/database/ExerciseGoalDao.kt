package com.example.app_sports_1110.database

import androidx.room.*
import com.example.app_sports_1110.model.ExerciseGoal
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseGoalDao {
    
    @Insert
    suspend fun insertGoal(goal: ExerciseGoal): Long
    
    @Update
    suspend fun updateGoal(goal: ExerciseGoal)
    
    @Delete
    suspend fun deleteGoal(goal: ExerciseGoal)
    
    @Query("SELECT * FROM exercise_goals WHERE userId = :userId AND isActive = 1")
    fun getActiveGoalsByUser(userId: Int): Flow<List<ExerciseGoal>>
    
    @Query("SELECT * FROM exercise_goals WHERE userId = :userId")
    fun getAllGoalsByUser(userId: Int): Flow<List<ExerciseGoal>>
    
    @Query("SELECT * FROM exercise_goals WHERE userId = :userId AND goalType = :goalType AND isActive = 1")
    fun getActiveGoalsByType(userId: Int, goalType: String): Flow<List<ExerciseGoal>>
    
    @Query("UPDATE exercise_goals SET isActive = 0 WHERE id = :goalId")
    suspend fun deactivateGoal(goalId: Int)
}