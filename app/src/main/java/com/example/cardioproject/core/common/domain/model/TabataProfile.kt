package com.example.cardioproject.core.common.domain.model

data class TabataProfile(
    val id: String,
    val name: String,
    val setsCount: Int,
    val repsCount: Int,
    val warmUpTimeSec: Int,
    val warmUpColorHex: Long = DEFAULT_WARM_UP_COLOR,
    val workoutTimeSec: Int,
    val workoutColorHex: Long = DEFAULT_WORKOUT_COLOR,
    val relaxTimeSec: Int,
    val relaxColorHex: Long = DEFAULT_RELAX_COLOR,
    val breakTimeSec: Int,
    val breakColorHex: Long = DEFAULT_BREAK_COLOR,
    val coolDownTimeSec: Int,
    val coolDownColorHex: Long = DEFAULT_COOL_DOWN_COLOR
) {
    companion object {
        const val DEFAULT_WARM_UP_COLOR = 0xFFFFBE80
        const val DEFAULT_WORKOUT_COLOR = 0xFF9EDCA4
        const val DEFAULT_RELAX_COLOR = 0xFFA5C8FF
        const val DEFAULT_BREAK_COLOR = 0xFFCFBCFF
        const val DEFAULT_COOL_DOWN_COLOR = 0xFF80D5C8
    }
}