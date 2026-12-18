package com.example.cardioproject.workout.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardioproject.workout.presentation.model.WorkoutSessionUi
import com.example.cardioproject.workout.presentation.model.WorkoutSessionUiMapper
import com.example.cardioproject.workout.presentation.model.withEdits
import com.example.cardioproject.core.common.presentation.model.toUiTag
import com.example.cardioproject.workout.domain.repository.WorkoutSessionRepository
import com.example.cardioproject.settings.domain.repository.SettingsRepository
import com.example.cardioproject.workout.domain.repository.WorkoutCsvFile
import com.example.cardioproject.workout.domain.usecase.ExportWorkoutsToCsvUseCase
import com.example.cardioproject.workout.domain.usecase.ImportWorkoutsFromCsvUseCase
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

class WorkoutHistoryViewModel(
    private val repository: WorkoutSessionRepository,
    private val settingsRepository: SettingsRepository,
    private val exportWorkoutsToCsv: ExportWorkoutsToCsvUseCase,
    private val importWorkoutsFromCsv: ImportWorkoutsFromCsvUseCase
) : ViewModel() {

    private val _csvBusy = MutableStateFlow(false)
    val csvBusy = _csvBusy.asStateFlow()
    private val csvResults = Channel<String>(Channel.BUFFERED)
    val csvMessages = csvResults.receiveAsFlow()

    private val mapper = WorkoutSessionUiMapper()

    val availableTags = settingsRepository.getTags()
        .map { tags -> tags.map { it.toUiTag(editable = false) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workouts = repository.getWorkoutHistory()
        .map { sessions -> sessions.map(mapper::summary) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun observeComparison(ids: List<String>) = combine(
        combine(ids.map { repository.getWorkoutById(it) }) { sessions ->
            sessions.filterNotNull()
        },
        settingsRepository.observeSettings()
    ) { sessions, settings ->
        sessions.map { mapper.chart(it, settings.heartRateZones) }
    }

    fun exportWorkouts(documentId: String, ids: List<String>) {
        if (ids.isEmpty()) return

        launchCsvOperation("Не удалось экспортировать тренировки") {
            val exported = exportWorkoutsToCsv(documentId, ids)
            if (exported == null) "Выбранная тренировка больше недоступна"
            else "Экспортировано тренировок: $exported"
        }
    }

    fun importWorkouts(documentId: String) {
        launchCsvOperation("Не удалось импортировать тренировки") {
            val (imported, skipped) = importWorkoutsFromCsv(documentId)
            when {
                imported == 0 && skipped == 0 -> "В CSV нет тренировок"
                skipped == 0 -> "Импортировано тренировок: $imported"
                else -> "Импортировано: $imported, уже в истории: $skipped"
            }
        }
    }

    private fun launchCsvOperation(errorMessage: String, operation: suspend () -> String) {
        if (!_csvBusy.compareAndSet(expect = false, update = true)) return

        viewModelScope.launch {
            try {
                csvResults.send(operation())
            } catch (error: CancellationException) {
                throw error
            } catch (error: WorkoutCsvFile.InvalidFormatException) {
                csvResults.send(error.message ?: "Некорректный CSV")
            } catch (error: Exception) {
                Log.w("WorkoutHistory", errorMessage, error)
                csvResults.send(errorMessage)
            } finally {
                _csvBusy.value = false
            }
        }
    }

    fun saveWorkout(sessionUi: WorkoutSessionUi) {
        viewModelScope.launch {
            val session = repository.getWorkoutById(sessionUi.id).firstOrNull() ?: return@launch
            repository.updateWorkout(session.withEdits(sessionUi))
        }
    }

    fun deleteWorkout(sessionUi: WorkoutSessionUi) {
        deleteWorkoutsByIds(listOf(sessionUi.id))
    }

    fun deleteWorkoutsByIds(ids: List<String>) {
        viewModelScope.launch {
            repository.deleteWorkoutsByIds(ids)
        }
    }

}