package com.example.cardioproject.workout.presentation.model

import com.example.cardioproject.core.common.presentation.model.WorkoutTagUi
import com.example.cardioproject.settings.domain.model.HeartRateZone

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
    val zones: List<HeartRateZone> = emptyList()
)