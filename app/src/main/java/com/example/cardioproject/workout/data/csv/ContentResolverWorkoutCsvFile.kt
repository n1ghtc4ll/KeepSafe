package com.example.cardioproject.workout.data.csv

import android.content.ContentResolver
import android.net.Uri
import com.example.cardioproject.workout.domain.model.WorkoutSession
import com.example.cardioproject.workout.domain.repository.WorkoutCsvFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class ContentResolverWorkoutCsvFile(
    private val contentResolver: ContentResolver
) : WorkoutCsvFile {
    override suspend fun read(documentId: String): List<WorkoutSession> = withContext(Dispatchers.IO) {
        val stream = contentResolver.openInputStream(Uri.parse(documentId))
            ?: throw IOException("Could not open the CSV input stream")
        try {
            stream.bufferedReader(Charsets.UTF_8).use(WorkoutCsv::read)
        } catch (error: IllegalArgumentException) {
            throw WorkoutCsvFile.InvalidFormatException(error)
        }
    }

    override suspend fun write(documentId: String, workouts: List<WorkoutSession>) {
        withContext(Dispatchers.IO) {
            val stream = contentResolver.openOutputStream(Uri.parse(documentId), "wt")
                ?: throw IOException("Could not open the CSV output stream")
            stream.bufferedWriter(Charsets.UTF_8).use { WorkoutCsv.write(it, workouts) }
        }
    }
}
