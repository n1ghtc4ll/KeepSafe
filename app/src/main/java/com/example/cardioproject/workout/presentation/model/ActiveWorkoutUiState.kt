package com.example.cardioproject.workout.presentation.model

import com.example.cardioproject.core.common.presentation.model.WorkoutTagUi
import com.example.cardioproject.settings.domain.model.HeartRateZone
import com.example.cardioproject.workout.domain.model.TabataPhaseStart
import com.example.cardioproject.workout.domain.model.WorkoutPhase
import com.example.cardioproject.core.common.util.formatAsHoursMinutesSeconds
import com.example.cardioproject.core.common.util.formatAsMinutesSeconds

data class ActiveWorkoutUiState(
    val currentPhase: WorkoutPhase = WorkoutPhase.WARMUP,
    val tabataTimerRemainingSec: Int = 0,
    val currentSet: Int = 1,
    val currentRep: Int = 1,
    val totalElapsedTimeSec: Int = 0,
    val currentHeartRate: Int = 0,
    val heartRateHistory: List<Int> = emptyList(),
    val tabataPhaseStarts: List<TabataPhaseStart> = emptyList(),
    val hrZones: List<HeartRateZone> = emptyList(),
    val isPaused: Boolean = false,
    val keepScreenOn: Boolean = false,
    val availableTags: List<WorkoutTagUi> = emptyList()
) {
    val tabataRemainingFormatted: String = tabataTimerRemainingSec.formatAsMinutesSeconds()
    val totalElapsedFormatted: String = totalElapsedTimeSec.formatAsHoursMinutesSeconds()
}
