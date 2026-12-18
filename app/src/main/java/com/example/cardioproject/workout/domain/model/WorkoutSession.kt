package com.example.cardioproject.workout.domain.model

import com.example.cardioproject.core.common.domain.model.Tag

import kotlinx.serialization.Serializable

@Serializable
data class TabataPhaseStart(
    val sampleIndex: Int,
    val phase: WorkoutPhase,
    val colorHex: Long
)

data class WorkoutSession(
    val id: String,
    val dateTimestamp: Long,
    val durationSec: Int,
    val title: String,
    val tag: Tag?,
    val averageHeartRate: Int?,
    val maxHeartRate: Int?,
    val minHeartRate: Int?,
    val heartRateHistory: List<Int>,
    val tabataPhaseStarts: List<TabataPhaseStart> = emptyList()
)
