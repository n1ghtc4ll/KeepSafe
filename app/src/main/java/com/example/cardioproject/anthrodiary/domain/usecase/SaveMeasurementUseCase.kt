package com.example.cardioproject.anthrodiary.domain.usecase

import com.example.cardioproject.anthrodiary.domain.model.AnthroMeasurement
import com.example.cardioproject.anthrodiary.domain.repository.AnthroDiaryRepository
import kotlinx.coroutines.flow.first

/**
 * Сырой ввод пользователя (строки прямо из текстовых полей UI, ещё не провалидированные).
 */
data class AnthroMeasurementRawInput(
    val weight: String,
    val chest: String,
    val waist: String,
    val hips: String,
    val biceps: String
)

sealed class SaveMeasurementResult {
    data object Success : SaveMeasurementResult()
    data class ValidationError(val message: String) : SaveMeasurementResult()
}

class SaveMeasurementUseCase(
    private val repository: AnthroDiaryRepository
) {
    suspend operator fun invoke(input: AnthroMeasurementRawInput): SaveMeasurementResult {
        val fields = listOf(input.weight, input.chest, input.waist, input.hips, input.biceps)
        if (fields.all { it.isBlank() }) {
            return SaveMeasurementResult.ValidationError("Введите хотя бы один параметр")
        }

        val (weight, chest, waist, hips, biceps) = fields.map { field ->
            if (field.isBlank()) null else field.toPositiveFloatOrNull()
                ?: return SaveMeasurementResult.ValidationError("Введите число больше нуля")
        }
        val previous = repository.observeLatestMeasurement().first()
        repository.addMeasurement(
            AnthroMeasurement(
                measuredAtEpochMillis = System.currentTimeMillis(),
                weightKg = weight ?: previous?.weightKg ?: 0f,
                chestCm = chest ?: previous?.chestCm ?: 0f,
                waistCm = waist ?: previous?.waistCm ?: 0f,
                hipsCm = hips ?: previous?.hipsCm ?: 0f,
                bicepsCm = biceps ?: previous?.bicepsCm ?: 0f
            )
        )
        return SaveMeasurementResult.Success
    }
}

private fun String.toPositiveFloatOrNull(): Float? =
    trim().replace(',', '.').toFloatOrNull()?.takeIf { it.isFinite() && it > 0f }