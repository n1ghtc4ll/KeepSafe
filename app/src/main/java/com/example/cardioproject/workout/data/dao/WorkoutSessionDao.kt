package com.example.cardioproject.workout.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.cardioproject.workout.data.entity.WorkoutSessionDbEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutSessionDbEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertImportedWorkout(workout: WorkoutSessionDbEntity): Long

    @Update
    suspend fun updateWorkout(workout: WorkoutSessionDbEntity)

    @Query("SELECT * FROM workout_session_history ORDER BY dateTimestamp DESC")
    fun getAllWorkouts(): Flow<List<WorkoutSessionDbEntity>>

    @Query("SELECT * FROM workout_session_history WHERE id = :id")
    fun getWorkoutById(id: String): Flow<WorkoutSessionDbEntity?>

    @Query("DELETE FROM workout_session_history WHERE id IN (:ids)")
    suspend fun deleteWorkoutsByIds(ids: List<String>)

    @Delete
    suspend fun deleteWorkout(workout: WorkoutSessionDbEntity)
}