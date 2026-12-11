package com.example.cardioproject.workout.domain.usecase

import com.example.cardioproject.workout.domain.repository.WorkoutCsvFile
import com.example.cardioproject.workout.domain.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.first

class ExportWorkoutsToCsvUseCase(
    private val repository: WorkoutSessionRepository,
    private val csvFile: WorkoutCsvFile
) {
    suspend operator fun invoke(documentId: String, ids: List<String>): Int? {
        val workouts = ids.distinct().map { id ->
            repository.getWorkoutById(id).first() ?: return null
        }
        csvFile.write(documentId, workouts)
        return workouts.size
    }
}
