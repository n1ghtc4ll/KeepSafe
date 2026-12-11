package com.example.cardioproject.workout.domain.usecase

import com.example.cardioproject.workout.domain.repository.WorkoutCsvFile
import com.example.cardioproject.workout.domain.repository.WorkoutSessionRepository

class ImportWorkoutsFromCsvUseCase(
    private val repository: WorkoutSessionRepository,
    private val csvFile: WorkoutCsvFile
) {
    data class ImportResult(val imported: Int, val skipped: Int)

    suspend operator fun invoke(documentId: String): ImportResult {
        val workouts = csvFile.read(documentId)
        if (workouts.isEmpty()) return ImportResult(imported = 0, skipped = 0)

        val imported = repository.importWorkouts(workouts)
        return ImportResult(imported = imported, skipped = workouts.size - imported)
    }
}
