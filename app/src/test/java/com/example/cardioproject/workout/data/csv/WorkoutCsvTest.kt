package com.example.cardioproject.workout.data.csv

import com.example.cardioproject.core.common.domain.model.Tag
import com.example.cardioproject.workout.domain.model.WorkoutSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.StringReader
import java.io.StringWriter

class WorkoutCsvTest {
    private val workout = WorkoutSession(
        id = "workout-1",
        dateTimestamp = 1_765_432_109_876L,
        durationSec = 1200,
        title = "Бег, \"лёгкий\"\nВ парке",
        tag = Tag("tag-1", "'Кардио", "#FF005AC1"),
        averageHeartRate = 145,
        maxHeartRate = 172,
        minHeartRate = 110,
        heartRateHistory = listOf(110, 145, 172)
    )

    @Test
    fun restoresTextTagsSamplesAndMissingValuesFromOneFile() {
        val workouts = listOf(
            workout,
            workout.copy(
                id = "workout-2",
                title = " =1+1",
                tag = null,
                averageHeartRate = null,
                maxHeartRate = null,
                minHeartRate = null,
                heartRateHistory = emptyList()
            )
        )

        val csv = export(workouts)
        assertTrue(csv.contains("\"' =1+1\""))
        assertEquals(workouts, WorkoutCsv.read(StringReader(csv)))
        assertEquals(workouts, WorkoutCsv.read(StringReader(csv.removePrefix("\uFEFF"))))
    }

    @Test
    fun rejectsInvalidDataAfterAValidWorkout() {
        val csv = export(listOf(workout)) +
            "\"workout-2\",not-a-date,120,Бег,,,,,,,\n"

        assertThrows(IllegalArgumentException::class.java) {
            WorkoutCsv.read(StringReader(csv))
        }
    }

    @Test
    fun rejectsUnclosedQuotedFields() {
        val csv = export(emptyList()) + "\"workout-1,123"
        assertThrows(IllegalArgumentException::class.java) {
            WorkoutCsv.read(StringReader(csv))
        }
    }

    private fun export(workouts: List<WorkoutSession>): String =
        StringWriter().also { WorkoutCsv.write(it, workouts) }.toString()
}
