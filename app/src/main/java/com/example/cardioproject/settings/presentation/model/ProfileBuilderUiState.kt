package com.example.cardioproject.settings.presentation.model

import com.example.cardioproject.workout.domain.model.TabataSetup

data class ProfileBuilderUiState(
    val id: String? = null,
    val name: String = "",
    val tabataSetup: TabataSetup.Custom = TabataSetup.Custom(
        setsCount = 0,
        repsCount = 0,

        warmUpTimeSec = 0,
        warmUpColorHex = 0xFFFF9800,

        workoutTimeSec = 0,
        workoutColorHex = 0xFF4CAF50,

        relaxTimeSec = 0,
        relaxColorHex = 0xFF2196F3,

        breakTimeSec = 0,
        breakColorHex = 0xFF9C27B0,

        coolDownTimeSec = 0,
        coolDownColorHex = 0xFF00BCD4
    )
)
