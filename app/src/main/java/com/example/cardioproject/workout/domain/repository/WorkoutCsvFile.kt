package com.example.cardioproject.workout.domain.repository

import com.example.cardioproject.workout.domain.model.WorkoutSession

interface WorkoutCsvFile {
    suspend fun read(documentId: String): List<WorkoutSession>
    suspend fun write(documentId: String, workouts: List<WorkoutSession>)

    class InvalidFormatException(cause: IllegalArgumentException) : Exception(cause.message, cause)
}
