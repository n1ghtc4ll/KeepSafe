package com.example.cardioproject.settings.presentation.model

import com.example.cardioproject.workout.domain.model.TabataSetup

data class ProfileBuilderUiState(
    val id: String? = null,
    val name: String = "",
    val tabataSetup: TabataSetup.Custom = TabataSetup.Custom()
)
