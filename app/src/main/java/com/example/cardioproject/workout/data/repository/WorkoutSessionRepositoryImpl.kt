package com.example.cardioproject.workout.data.repository

import androidx.room.withTransaction
import com.example.cardioproject.core.common.data.dao.TagDao
import com.example.cardioproject.core.common.data.db.AppDatabase
import com.example.cardioproject.core.common.data.mapper.toDomain
import com.example.cardioproject.core.common.data.mapper.toEntity
import com.example.cardioproject.workout.data.dao.WorkoutSessionDao
import com.example.cardioproject.workout.data.mapper.toDomain
import com.example.cardioproject.workout.data.mapper.toEntity
import com.example.cardioproject.workout.domain.model.WorkoutSession
import com.example.cardioproject.workout.domain.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkoutSessionRepositoryImpl(
    private val workoutDao: WorkoutSessionDao,
    private val tagDao: TagDao,
    private val database: AppDatabase
): WorkoutSessionRepository {
    override suspend fun saveWorkoutResult(session: WorkoutSession) {
        workoutDao.insertWorkout(session.toEntity())
    }

    override suspend fun updateWorkout(session: WorkoutSession) {
        workoutDao.updateWorkout(session.toEntity())
    }

    override suspend fun importWorkouts(workouts: List<WorkoutSession>): Int =
        database.withTransaction {
            var imported = 0
            for (workout in workouts) {
                if (workoutDao.insertImportedWorkout(workout.toEntity()) == -1L) continue
                workout.tag?.let { tag ->
                    if (tagDao.getTagById(tag.id) == null) tagDao.insertTag(tag.toEntity())
                }
                imported++
            }
            imported
        }

    override fun getWorkoutHistory(): Flow<List<WorkoutSession>> {
        return workoutDao.getAllWorkouts().map { workoutEntityList ->
            workoutEntityList.map { workoutEntity ->
                val domainTag = workoutEntity.tagId?.let { id -> tagDao.getTagById(id)?.toDomain() }

                workoutEntity.toDomain(domainTag)
            }
        }
    }

    override fun getWorkoutById(id: String): Flow<WorkoutSession?> {
        return workoutDao.getWorkoutById(id).map { entity ->
            val domainTag = entity?.tagId?.let { tagId -> tagDao.getTagById(tagId)?.toDomain() }
            entity?.toDomain(domainTag)
        }
    }

    override suspend fun deleteWorkout(session: WorkoutSession) {
        workoutDao.deleteWorkout(session.toEntity())
    }

    override suspend fun deleteWorkoutsByIds(ids: List<String>) {
        workoutDao.deleteWorkoutsByIds(ids)
    }
}