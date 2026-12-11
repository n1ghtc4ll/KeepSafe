package com.example.cardioproject.workout.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardioproject.workout.presentation.model.WorkoutSessionUi
import com.example.cardioproject.core.common.presentation.model.WorkoutTagUi
import com.example.cardioproject.core.common.presentation.model.toDomain
import com.example.cardioproject.core.common.presentation.model.toUiTag
import com.example.cardioproject.workout.domain.model.WorkoutSession
import com.example.cardioproject.workout.domain.repository.WorkoutSessionRepository
import com.example.cardioproject.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WorkoutHistoryViewModel(
    private val repository: WorkoutSessionRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    val availableTags = settingsRepository.getTags()
        .map { tags -> tags.map { it.toUiTag(editable = false) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workouts = repository.getWorkoutHistory()
        .map { sessions -> sessions.map { it.toUi() } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun observeComparison(ids: List<String>) = combine(
        combine(ids.map { repository.getWorkoutById(it) }) { sessions ->
            sessions.filterNotNull().map { session -> session.toUi() }
        },
        settingsRepository.observeSettings()
    ) { sessions, settings ->
        sessions.map { it.copy(zones = settings.heartRateZones) }
    }

    private fun WorkoutSession.toUi(): WorkoutSessionUi {
        val date = Date(dateTimestamp)
        val hours = durationSec / 3600
        val minutes = durationSec % 3600 / 60
        val seconds = durationSec % 60
        return WorkoutSessionUi(
            id = id,
            title = title,
            date = dateFormat.format(date),
            time = timeFormat.format(date),
            duration = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds),
            tag = tag?.toUiTag(false) ?: WorkoutTagUi("0", "Без тега", "#808080", false),
            heartRateHistory = heartRateHistory
        )
    }

    fun saveWorkout(sessionUi: WorkoutSessionUi) {
        viewModelScope.launch {
            val session = repository.getWorkoutById(sessionUi.id).firstOrNull() ?: return@launch
            repository.updateWorkout(session.copy(title = sessionUi.title, tag = sessionUi.tag.toDomain()))
        }
    }

    fun deleteWorkout(sessionUi: WorkoutSessionUi) {
        viewModelScope.launch {
            val session = WorkoutSession(
                id = sessionUi.id,
                dateTimestamp = 0,
                durationSec = 0,
                title = sessionUi.title,
                tag = sessionUi.tag.toDomain(),
                averageHeartRate = 0,
                maxHeartRate = null,
                minHeartRate = null,
                heartRateHistory = emptyList()
            )
            repository.deleteWorkout(session)
        }
    }

    fun deleteWorkoutsByIds(ids: List<String>) {
        viewModelScope.launch {
            repository.deleteWorkoutsByIds(ids)
        }
    }

}