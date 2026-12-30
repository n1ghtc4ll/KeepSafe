package com.example.cardioproject.core.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.cardioproject.core.common.domain.model.TabataProfile

val PurplePrimary = Color(0xFF6750A4)
val WhiteBg = Color(0xFFFFFFFF)
val GraySurface = Color(0xFFF5F5F7)
val GrayInput = Color(0xFFEEEEEE)
val TextDark = Color(0xFF1A1A1E)
val TextGray = Color(0xFF737379)
val DividerGray = Color(0xFFE0E0E4)
val AlertRed = Color(0xFFD32F2F)
val TabataPurpleBg = Color(0xFFF3EDF7)

val StartWorkoutGreen = Color(0xFF2E7D32)

val UnknownZoneColor = Color.White
val Zone1Blue = Color(0xFF0B7DBE)
val Zone2Green = Color(0xFF2F8900)
val Zone3Yellow = Color(0xFF8A7600)
val Zone4Orange = Color(0xFFBD5700)
val Zone5Red = Color(0xFFEA1D00)

val HeartRateZoneContainers = mapOf(
    Zone1Blue to Color(0xFFB4DCFF),
    Zone2Green to Color(0xFFB5E9A1),
    Zone3Yellow to Color(0xFFFFE58B),
    Zone4Orange to Color(0xFFFFDCC3),
    Zone5Red to Color(0xFFFFB4AB),
)

val HeartRateCurveRed = Color(0xFFB3261E)

val WorkoutComparisonColors = listOf(
    HeartRateCurveRed,
    Color(0xFF005AC1),
    Color(0xFF006B5F),
    Color(0xFF6750A4),
    Color(0xFF795900),
)

val TabataPhaseColorsPalette = listOf(
    0xFFFFB4AB, 0xFFFFB1C8, 0xFFE8B5F7, TabataProfile.DEFAULT_BREAK_COLOR,
    0xFFB9C3FF, TabataProfile.DEFAULT_RELAX_COLOR, 0xFF91D5FF, 0xFF80DEEA,
    TabataProfile.DEFAULT_COOL_DOWN_COLOR, TabataProfile.DEFAULT_WORKOUT_COLOR, 0xFFC1E493, 0xFFDBE88C,
    0xFFFFEE93, 0xFFFFD778, TabataProfile.DEFAULT_WARM_UP_COLOR, 0xFFFFAB91,
    0xFFE7BDB2, 0xFFD1CDD4, 0xFFB3CBD6
)
