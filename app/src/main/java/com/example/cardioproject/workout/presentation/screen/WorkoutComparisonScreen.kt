package com.example.cardioproject.workout.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.example.cardioproject.core.ui.components.AppThemeTopBar
import com.example.cardioproject.core.ui.theme.WorkoutComparisonColors
import com.example.cardioproject.workout.presentation.model.WorkoutSessionUi
import com.example.cardioproject.workout.ui.components.HeartRateChartSeries
import com.example.cardioproject.workout.ui.components.HeartRateChartWithZones

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutComparisonScreen(
    workouts: List<WorkoutSessionUi>?,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            AppThemeTopBar(title = "Сравнение тренировок", onBackClick = onBackClick)
        }
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        when {
            workouts == null -> Box(modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            workouts.size < 2 -> Box(modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                Text("Для сравнения нужны две доступные тренировки")
            }

            else -> WorkoutComparisonChart(workouts, modifier)
        }
    }
}

@Composable
private fun WorkoutComparisonChart(workouts: List<WorkoutSessionUi>, modifier: Modifier) {
    val series = remember(workouts) {
        workouts.mapIndexed { index, workout ->
            HeartRateChartSeries(
                readings = workout.heartRateHistory,
                color = WorkoutComparisonColors[index % WorkoutComparisonColors.size],
                dashed = index % 2 == 1
            )
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("График пульса", style = MaterialTheme.typography.titleMedium)
                if (series.any { it.readings.isNotEmpty() }) {
                    HeartRateChartWithZones(
                        series = series,
                        zones = workouts.first().zones,
                        modifier = Modifier.height(260.dp)
                    )
                    Text(
                        text = "Номер измерения",
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text("В выбранных тренировках нет измерений пульса")
                }
            }
        }
        items(workouts.zip(series), key = { (workout, _) -> workout.id }) { (workout, curve) ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (curve.readings.isNotEmpty()) {
                    Canvas(Modifier.size(width = 28.dp, height = 16.dp)) {
                        drawLine(
                            color = curve.color,
                            start = Offset(0f, center.y),
                            end = Offset(size.width, center.y),
                            strokeWidth = 2.5.dp.toPx(),
                            pathEffect = curve.linePathEffect(8.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
                Column {
                    Text(workout.title.ifBlank { workout.tag.name }, style = MaterialTheme.typography.bodyLarge)
                    val noData = if (curve.readings.isEmpty()) " • Нет данных пульса" else ""
                    Text(
                        text = "${workout.date}, ${workout.time} • ${workout.duration}$noData",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
