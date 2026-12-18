package com.example.cardioproject.anthrodiary.domain.model

data class AnthroMeasurement(
    val id: Long = 0,
    val measuredAtEpochMillis: Long,
    val weightKg: Float,
    val chestCm: Float,
    val waistCm: Float,
    val hipsCm: Float,
    val bicepsCm: Float
)