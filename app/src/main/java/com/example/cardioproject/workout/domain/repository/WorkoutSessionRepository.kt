package com.example.cardioproject.workout.domain.repository

import com.example.cardioproject.workout.domain.model.WorkoutSession
import kotlinx.coroutines.flow.Flow

interface WorkoutSessionRepository {
    suspend fun saveWorkoutResult(session: WorkoutSession)
    suspend fun updateWorkout(session: WorkoutSession)
    suspend fun importWorkouts(workouts: List<WorkoutSession>): Int
    fun getWorkoutHistory(): Flow<List<WorkoutSession>>
    fun getWorkoutById(id: String): Flow<WorkoutSession?>
    suspend fun deleteWorkout(session: WorkoutSession)
    suspend fun deleteWorkoutsByIds(ids: List<String>)
}