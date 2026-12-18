package com.example.cardioproject.workout.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardioproject.workout.presentation.model.WorkoutSessionUiMapper
import com.example.cardioproject.workout.presentation.model.withEdits
import com.example.cardioproject.core.common.presentation.model.toUiTag
import com.example.cardioproject.settings.domain.repository.SettingsRepository
import com.example.cardioproject.workout.domain.repository.WorkoutSessionRepository
import com.example.cardioproject.workout.presentation.model.WorkoutSessionUi
import com.example.cardioproject.workout.domain.usecase.ExportWorkoutsToCsvUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkoutDetailsViewModel(
    private val workoutId: String,
    private val repository: WorkoutSessionRepository,
    settingsRepository: SettingsRepository,
    private val exportWorkoutsToCsv: ExportWorkoutsToCsvUseCase
) : ViewModel() {

    private val _csvBusy = MutableStateFlow(false)
    val csvBusy = _csvBusy.asStateFlow()
    private val csvResults = Channel<String>(Channel.BUFFERED)
    val csvMessages = csvResults.receiveAsFlow()

    private val mapper = WorkoutSessionUiMapper()

    val availableTags = settingsRepository.getTags()
        .map { tags -> tags.map { it.toUiTag(editable = false) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workout = combine(
        repository.getWorkoutById(workoutId),
        settingsRepository.observeSettings()
    ) { domainSession, settings ->
        domainSession?.let { mapper.details(it, settings.heartRateZones) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun exportWorkout(documentId: String) {
        if (!_csvBusy.compareAndSet(expect = false, update = true)) return

        viewModelScope.launch {
            try {
                val exported = exportWorkoutsToCsv(documentId, listOf(workoutId))
                csvResults.send(
                    if (exported == null) "Тренировка больше недоступна" else "Тренировка экспортирована"
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val errorMessage = "Не удалось экспортировать тренировку"
                Log.w("WorkoutDetails", errorMessage, error)
                csvResults.send(errorMessage)
            } finally {
                _csvBusy.value = false
            }
        }
    }

    fun saveWorkout(workout: WorkoutSessionUi) {
        viewModelScope.launch {
            val session = repository.getWorkoutById(workoutId).firstOrNull() ?: return@launch
            repository.updateWorkout(session.withEdits(workout))
        }
    }
}
