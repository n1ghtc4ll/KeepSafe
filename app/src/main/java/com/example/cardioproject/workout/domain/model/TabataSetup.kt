package com.example.cardioproject.workout.domain.model

import com.example.cardioproject.core.common.domain.model.TabataProfile

sealed interface TabataSetup {
    data class Preset(
        val profile: TabataProfile
    ) : TabataSetup

    data class Custom(
        val setsCount: Int = 0,
        val repsCount: Int = 0,
        val warmUpTimeSec: Int = 0,
        val warmUpColorHex: Long = TabataProfile.DEFAULT_WARM_UP_COLOR,
        val workoutTimeSec: Int = 0,
        val workoutColorHex: Long = TabataProfile.DEFAULT_WORKOUT_COLOR,
        val relaxTimeSec: Int = 0,
        val relaxColorHex: Long = TabataProfile.DEFAULT_RELAX_COLOR,
        val breakTimeSec: Int = 0,
        val breakColorHex: Long = TabataProfile.DEFAULT_BREAK_COLOR,
        val coolDownTimeSec: Int = 0,
        val coolDownColorHex: Long = TabataProfile.DEFAULT_COOL_DOWN_COLOR
    ) : TabataSetup
}