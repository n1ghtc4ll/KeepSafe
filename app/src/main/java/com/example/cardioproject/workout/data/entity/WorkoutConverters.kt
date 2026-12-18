package com.example.cardioproject.workout.data.entity

import androidx.room.TypeConverter
import com.example.cardioproject.workout.domain.model.TabataPhaseStart
import kotlinx.serialization.json.Json

class WorkoutConverters {
    @TypeConverter
    fun fromPhaseStarts(value: List<TabataPhaseStart>): String = Json.encodeToString(value)

    @TypeConverter
    fun toPhaseStarts(value: String): List<TabataPhaseStart> = Json.decodeFromString(value)

    @TypeConverter
    fun fromHeartRateList(value: List<Int>): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun toHeartRateList(value: String): List<Int> {
        if (value.isBlank()) return emptyList()
        return Json.decodeFromString(value)
    }
}