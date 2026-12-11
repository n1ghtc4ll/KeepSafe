package com.example.cardioproject.workout.presentation.viewmodel

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardioproject.core.bluetooth.data.BleConnectionManager
import com.example.cardioproject.core.common.presentation.model.WorkoutTagUi
import com.example.cardioproject.core.common.presentation.model.toDomain
import com.example.cardioproject.core.common.presentation.model.toUiTag
import com.example.cardioproject.settings.domain.repository.SettingsRepository
import com.example.cardioproject.workout.domain.model.WorkoutPhase
import com.example.cardioproject.workout.domain.model.WorkoutSession
import com.example.cardioproject.workout.domain.model.WorkoutSettings
import com.example.cardioproject.workout.domain.repository.WorkoutSessionRepository
import com.example.cardioproject.workout.domain.usecase.StartWorkoutTimerUseCase
import com.example.cardioproject.workout.presentation.model.ActiveWorkoutUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

class ActiveWorkoutViewModel(
    private val startTimerUseCase: StartWorkoutTimerUseCase,
    private val workoutRepository: WorkoutSessionRepository,
    private val settingsRepository: SettingsRepository,
    private val bleConnectionManager: BleConnectionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActiveWorkoutUiState())
    val uiState = _uiState.asStateFlow()

    private var workoutJob: Job? = null

    private val heartRateHistory = mutableListOf<Int>()
    private var currentSettings: WorkoutSettings? = null
    private var sessionStartTime: Long = 0

    private var toneGenerator: ToneGenerator? = null
    private var isPhaseSoundEnabled = true
    private var isCriticalPulseAlertEnabled = true
    private var isCurrentlyInCriticalZone = false
    private var signalVolume = 0.6f

    init {
        loadAvailableTags()
    }

    private fun loadAvailableTags() {
        viewModelScope.launch {
            val tags = settingsRepository.getTags()
            _uiState.update {
                it.copy(availableTags = tags.first().map { domainTag -> domainTag.toUiTag() })
            }
        }
    }

    fun startWorkout(settings: WorkoutSettings) {
        if (workoutJob != null) return

        currentSettings = settings
        sessionStartTime = System.currentTimeMillis()

        workoutJob = viewModelScope.launch {
            launch { observeWorkoutSettings() }
            launch { observeHeartRate() }
            launch { runTimer(settings) }
        }
    }

    private suspend fun observeWorkoutSettings() {
        settingsRepository.observeSettings().collect { trainingSettings ->
            isPhaseSoundEnabled = trainingSettings.phaseSoundEnabled
            isCriticalPulseAlertEnabled = trainingSettings.criticalPulseAlertEnabled

            if (signalVolume != trainingSettings.signalVolume || toneGenerator == null) {
                signalVolume = trainingSettings.signalVolume
                val volumeInt = (signalVolume * 100).toInt().coerceIn(0, 100)
                toneGenerator?.release()
                toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, volumeInt)
            }

            _uiState.update { it.copy(
                hrZones = trainingSettings.heartRateZones,
                keepScreenOn = trainingSettings.keepScreenOnEnabled
            ) }
        }
    }

    private suspend fun observeHeartRate() {
        bleConnectionManager.heartRateBpm.collect { bpm ->
            if (bpm > 0) onNewHeartRateReceived(bpm)
        }
    }

    private suspend fun runTimer(settings: WorkoutSettings) {
        if (settings.isTabataEnabled && settings.tabataSetup != null) {
            startTimerUseCase(settings.tabataSetup, { _uiState.value.isPaused }).collect { timerState ->
                playPhaseChangeSound(
                    remainingSeconds = timerState.timeRemainingSec,
                    phaseEnded = _uiState.value.tabataTimerRemainingSec == 1
                )

                _uiState.update { it.copy(
                    currentPhase = timerState.currentPhase,
                    tabataTimerRemainingSec = timerState.timeRemainingSec,
                    currentSet = timerState.currentSet,
                    currentRep = timerState.currentRep,
                    totalElapsedTimeSec = timerState.totalElapsedTimeSec
                )}

                if (timerState.currentPhase == WorkoutPhase.FINISHED) {
                    finishWorkout()
                }
            }
        } else {
            var elapsed = 0
            while (true) {
                var msWaited = 0
                while (msWaited < 1000) {
                    delay(100.milliseconds)
                    if (!_uiState.value.isPaused) {
                        msWaited += 100
                    }
                }
                elapsed++
                _uiState.update {
                    it.copy(
                        currentPhase = WorkoutPhase.WORKOUT,
                        totalElapsedTimeSec = elapsed,
                        tabataTimerRemainingSec = elapsed
                    )
                }
            }
        }
    }

    private fun playPhaseChangeSound(remainingSeconds: Int, phaseEnded: Boolean) {
        if (!isPhaseSoundEnabled) return

        when {
            phaseEnded -> toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT)
            remainingSeconds in 1..3 -> toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
        }
    }

    fun onNewHeartRateReceived(bpm: Int) {
        heartRateHistory.add(bpm)
        
        val zones = _uiState.value.hrZones
        if (zones.isNotEmpty() && isCriticalPulseAlertEnabled) {
            val criticalZoneThreshold = zones.last().lowerBpm
            val isNowCritical = bpm >= criticalZoneThreshold
            
            if (isNowCritical && !isCurrentlyInCriticalZone) {
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 500)
            }
            isCurrentlyInCriticalZone = isNowCritical
        }
        
        _uiState.update { state ->
            state.copy(
                currentHeartRate = bpm,
                heartRateHistory = state.heartRateHistory + bpm
            )
        }
    }

    fun togglePause() {
        _uiState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun stopWorkout(title: String, tag: WorkoutTagUi?) {
        currentSettings = currentSettings?.copy(title = title, selectedTag = tag?.toDomain())
        finishWorkout()
    }

    private fun finishWorkout() {
        workoutJob?.cancel()
        _uiState.update { it.copy(currentPhase = WorkoutPhase.FINISHED) }
        saveSessionToDatabase()
    }

    private fun saveSessionToDatabase() {
        val settings = currentSettings ?: return
        val finalState = _uiState.value

        viewModelScope.launch {
            val session = WorkoutSession(
                id = UUID.randomUUID().toString(),
                dateTimestamp = sessionStartTime,
                durationSec = finalState.totalElapsedTimeSec,
                title = settings.title,
                tag = settings.selectedTag,
                averageHeartRate = if (heartRateHistory.isNotEmpty()) heartRateHistory.average()
                    .toInt() else 0,
                maxHeartRate = heartRateHistory.maxOrNull(),
                minHeartRate = heartRateHistory.minOrNull(),
                heartRateHistory = heartRateHistory.toList()
            )
            workoutRepository.saveWorkoutResult(session)
        }
    }

    override fun onCleared() {
        toneGenerator?.release()
    }
}