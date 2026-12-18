package com.example.cardioproject.workout.presentation.screen

import android.R
import com.example.cardioproject.workout.ui.components.HeartRateChartWithZones
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardioproject.workout.presentation.model.WorkoutSessionUi
import androidx.core.graphics.toColorInt
import com.example.cardioproject.core.common.presentation.model.WorkoutTagUi
import com.example.cardioproject.workout.ui.components.WorkoutEditDialog

private val BackgroundColor = Color(0xFFF4F4F6)
private val CardBackground = Color(0xFFFFFFFF)
private val AccentPurple = Color(0xFF6750A4)
private val TextDark = Color(0xFF1D1B20)
private val TextGray = Color(0xFF79747E)

@Composable
fun WorkoutDetailsScreen(
    workout: WorkoutSessionUi,
    onBackClick: () -> Unit = {},
    onWorkoutUpdated: (WorkoutSessionUi) -> Unit = {},
    availableTags: List<WorkoutTagUi> = emptyList(),
    onExportWorkout: () -> Unit = {},
    csvActionsEnabled: Boolean = true
) {
    var showEditDialog by remember(workout.id) { mutableStateOf(false) }
    val currentTag = workout.tag

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = TextDark
                )
            }
            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = workout.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Text(
                    text = "${workout.date}, ${workout.time} • ${workout.duration}",
                    fontSize = 14.sp,
                    color = TextGray
                )
            }

            IconButton(onClick = { showEditDialog = true }) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Редактировать тренировку",
                    tint = TextGray
                )
            }

            IconButton(onClick = onExportWorkout, enabled = csvActionsEnabled) {
                Icon(
                    painter = painterResource(R.drawable.ic_menu_save),
                    contentDescription = "Экспорт тренировки в CSV",
                    tint = AccentPurple
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Тег тренировки:", fontSize = 16.sp, color = TextDark)
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .background(
                        try { Color(currentTag.color.toColorInt()) } catch(_: Exception) { MaterialTheme.colorScheme.primary },
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = currentTag.name, color = Color.White, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "График пульса",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(8.dp))
        HeartRateChartWithZones(
            heartRateHistory = workout.heartRateHistory,
            phases = workout.tabataPhaseStarts,
            zones = workout.zones,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Статистика",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Средний пульс",
                value = if (workout.averageHeartRate > 0) "${workout.averageHeartRate}" else "—",
                unit = "уд/мин"
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Макс. пульс",
                value = if (workout.maxHeartRate > 0) "${workout.maxHeartRate}" else "—",
                unit = "уд/мин"
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Мин. пульс",
                value = if (workout.minHeartRate > 0) "${workout.minHeartRate}" else "—",
                unit = "уд/мин"
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Длительность",
                value = workout.duration,
                unit = ""
            )
        }
    }

    if (showEditDialog) {
        WorkoutEditDialog(
            initialSession = workout,
            availableTags = availableTags,
            onDismiss = { showEditDialog = false },
            onSave = { updatedWorkout ->
                onWorkoutUpdated(updatedWorkout)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, title: String, value: String, unit: String) {
    Column(
        modifier = modifier
            .background(CardBackground, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(text = title, fontSize = 14.sp, color = TextGray)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = AccentPurple)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = unit,
                fontSize = 14.sp,
                color = TextGray,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}



@Preview(showBackground = true)
@Composable
fun WorkoutDetailsPreview() {
    val sampleWorkout = WorkoutSessionUi(
        id = "1",
        title = "Утренняя пробежка",
        date = "15.07.2023",
        time = "08:00",
        duration = "00:45:00",
        tag = WorkoutTagUi("t1", "Общая", "#009951", false)
    )
    WorkoutDetailsScreen(workout = sampleWorkout)
}