package com.example.cardioproject.workout.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardioproject.core.common.presentation.model.WorkoutTagUi
import com.example.cardioproject.core.common.presentation.model.toDomain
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    private val untagged = WorkoutTagUi("0", "Без тега", "#808080", false)

    val availableTags = settingsRepository.getTags()
        .map { tags -> tags.map { it.toUiTag(editable = false) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workout = combine(
        repository.getWorkoutById(workoutId),
        settingsRepository.observeSettings()
    ) { domainSession, settings ->
        if (domainSession == null) return@combine null

        val dateObj = Date(domainSession.dateTimestamp)
        val h = domainSession.durationSec / 3600
        val m = (domainSession.durationSec % 3600) / 60
        val s = domainSession.durationSec % 60
        val durationString = String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)

        val uiTag = domainSession.tag?.toUiTag(editable = false) ?: untagged

        val avgHr = domainSession.averageHeartRate ?: if (domainSession.heartRateHistory.isNotEmpty()) domainSession.heartRateHistory.average().toInt() else 0
        val maxHr = domainSession.maxHeartRate ?: (domainSession.heartRateHistory.maxOrNull() ?: 0)
        val minHr = domainSession.minHeartRate ?: (domainSession.heartRateHistory.minOrNull() ?: 0)

        WorkoutSessionUi(
            id = domainSession.id,
            title = domainSession.title.ifBlank { uiTag.name },
            date = dateFormat.format(dateObj),
            time = timeFormat.format(dateObj),
            duration = durationString,
            tag = uiTag,
            isSelected = false,
            heartRateHistory = domainSession.heartRateHistory,
            averageHeartRate = avgHr,
            maxHeartRate = maxHr,
            minHeartRate = minHr,
            zones = settings.heartRateZones
        )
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
            val tag = workout.tag.takeUnless { it.id == untagged.id }?.toDomain()
            repository.updateWorkout(session.copy(title = workout.title, tag = tag))
        }
    }
}
