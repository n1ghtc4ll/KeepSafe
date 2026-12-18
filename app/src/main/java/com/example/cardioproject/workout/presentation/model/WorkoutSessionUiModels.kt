package com.example.cardioproject.workout.presentation.model

import com.example.cardioproject.core.common.presentation.model.WorkoutTagUi
import com.example.cardioproject.core.common.presentation.model.toDomain
import com.example.cardioproject.core.common.presentation.model.toUiTag
import com.example.cardioproject.core.common.util.formatAsHoursMinutesSeconds
import com.example.cardioproject.settings.domain.model.HeartRateZone
import com.example.cardioproject.workout.domain.model.TabataPhaseStart
import com.example.cardioproject.workout.domain.model.WorkoutSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WorkoutSessionUi(
    val id: String,
    var title: String,
    val date: String,
    val time: String,
    val duration: String,
    var tag: WorkoutTagUi,
    var isSelected: Boolean = false,
    val heartRateHistory: List<Int> = emptyList(),
    val averageHeartRate: Int = 0,
    val maxHeartRate: Int = 0,
    val minHeartRate: Int = 0,
    val zones: List<HeartRateZone> = emptyList(),
    val tabataPhaseStarts: List<TabataPhaseStart> = emptyList()
)

private val untagged = WorkoutTagUi("0", "Без тега", "#808080", false)

internal class WorkoutSessionUiMapper {
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    fun summary(session: WorkoutSession): WorkoutSessionUi {
        val date = Date(session.dateTimestamp)
        return WorkoutSessionUi(
            id = session.id,
            title = session.title,
            date = dateFormat.format(date),
            time = timeFormat.format(date),
            duration = session.durationSec.formatAsHoursMinutesSeconds(),
            tag = session.tag?.toUiTag(editable = false) ?: untagged
        )
    }

    fun chart(session: WorkoutSession, zones: List<HeartRateZone>): WorkoutSessionUi =
        summary(session).copy(heartRateHistory = session.heartRateHistory, zones = zones)

    fun details(session: WorkoutSession, zones: List<HeartRateZone>): WorkoutSessionUi {
        val workout = chart(session, zones)
        val samples = session.heartRateHistory
        return workout.copy(
            title = session.title.ifBlank { workout.tag.name },
            tabataPhaseStarts = session.tabataPhaseStarts,
            averageHeartRate = session.averageHeartRate ?: if (samples.isEmpty()) 0 else samples.average().toInt(),
            maxHeartRate = session.maxHeartRate ?: samples.maxOrNull() ?: 0,
            minHeartRate = session.minHeartRate ?: samples.minOrNull() ?: 0
        )
    }
}

internal fun WorkoutSession.withEdits(edited: WorkoutSessionUi): WorkoutSession =
    copy(title = edited.title, tag = edited.tag.takeUnless { it.id == untagged.id }?.toDomain())