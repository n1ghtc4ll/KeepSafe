package com.example.cardioproject.workout.presentation.screen

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cardioproject.core.ui.components.AppThemeTopBar
import com.example.cardioproject.core.ui.components.OutlinedDropdownMenu
import com.example.cardioproject.core.ui.theme.KeepSafeProjectTheme
import com.example.cardioproject.core.ui.theme.spacing
import com.example.cardioproject.workout.presentation.model.WorkoutSessionUi
import com.example.cardioproject.core.common.presentation.model.WorkoutTagUi


private const val MaxComparisonWorkouts = 5

// Глобальные моковые теги для доступа из разных экранов
val defaultTags = mutableStateListOf(
    WorkoutTagUi("t1", "Общая", "#009951", false),
    WorkoutTagUi("t2", "Силовая", "#C00F0C", false),
    WorkoutTagUi("t3", "Легкая", "#E6A000", false)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutHistoryScreen(
    workouts: List<WorkoutSessionUi>,
    availableTags: List<WorkoutTagUi> = defaultTags,
    onBackClick: () -> Unit = {},
    onWorkoutClick: (String) -> Unit = {},
    onEditWorkout: (WorkoutSessionUi) -> Unit = {},
    onDeleteWorkout: (WorkoutSessionUi) -> Unit = {},
    onDeleteWorkouts: (List<String>) -> Unit = {},
    onCompareWorkouts: (List<String>) -> Unit = {}
) {
    var showFilterDialog by remember { mutableStateOf(false) }
    var showPeriodDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    var selectedIds by rememberSaveable { mutableStateOf(emptyList<String>()) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("Все") }

    var showEditDialog by remember { mutableStateOf(false) }
    var workoutToEdit by remember { mutableStateOf<WorkoutSessionUi?>(null) }

    val filteredWorkouts = workouts.filter { session ->
        val matchesSearch = session.title.contains(searchQuery, ignoreCase = true)
        val matchesType = selectedTypeFilter == "Все" || session.tag.name == selectedTypeFilter
        matchesSearch && matchesType
    }

    Scaffold(
        topBar = {
            AppThemeTopBar(
                title = "История тренировок",
                onBackClick = onBackClick
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(
                    vertical = MaterialTheme.spacing.small,
                    horizontal = MaterialTheme.spacing.medium
                ),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedIds.isEmpty()) {
                    Button(
                        onClick = { showFilterDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Фильтр", style = MaterialTheme.typography.bodyLarge)
                    }

                    Button(
                        onClick = { showPeriodDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Filled.DateRange, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Период", style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    Button(
                        onClick = { onCompareWorkouts(selectedIds) },
                        enabled = selectedIds.size in 2..MaxComparisonWorkouts,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Filled.BarChart, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Сравнение", style = MaterialTheme.typography.bodyLarge)
                    }

                    Button(
                        onClick = { showDeleteConfirmDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Удалить (${selectedIds.size})", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            if (selectedIds.size > MaxComparisonWorkouts) {
                Text(
                    text = "Для сравнения выберите не больше $MaxComparisonWorkouts тренировок",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (filteredWorkouts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Тренировок не найдено",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredWorkouts) { session ->
                        val isSelected = selectedIds.contains(session.id)
                        WorkoutCompactItem(
                            session = session.copy(isSelected = isSelected),
                            onClick = { onWorkoutClick(session.id) },
                            onEditClick = {
                                workoutToEdit = session
                                showEditDialog = true
                            },
                            onDeleteClick = { onDeleteWorkout(session) },
                            onCheckedChange = { isChecked ->
                                selectedIds = if (isChecked) {
                                    selectedIds + session.id
                                } else {
                                    selectedIds - session.id
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Удаление тренировок") },
            text = {
                Text("Вы действительно хотите удалить выбранные тренировки (${selectedIds.size})?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteWorkouts(selectedIds)
                        selectedIds = emptyList()
                        showDeleteConfirmDialog = false
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Отмена", color = MaterialTheme.colorScheme.secondary)
                }
            }
        )
    }

    if (showPeriodDialog) {
        var startDate by remember { mutableStateOf("01.07.2023") }
        var endDate by remember { mutableStateOf("31.07.2023") }

        AlertDialog(
            onDismissRequest = { showPeriodDialog = false },
            title = { Text("Выберите период") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("От (ДД.ММ.ГГГГ)") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("До (ДД.ММ.ГГГГ)") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPeriodDialog = false }) {
                    Text("Применить", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPeriodDialog = false }) {
                    Text("Отмена", color = MaterialTheme.colorScheme.secondary)
                }
            }
        )
    }

    if (showFilterDialog) {
        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            title = { 
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Фильтр тренировок")
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Поиск по названию") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Тип тренировки:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    val types = listOf("Все") + availableTags.map { it.name }
                    types.forEach { type ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTypeFilter = type }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = selectedTypeFilter == type,
                                onClick = { selectedTypeFilter = type }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = type)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFilterDialog = false }) {
                    Text("Готово", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }

    if (showEditDialog && workoutToEdit != null) {
        val sessionToEdit = workoutToEdit!!
        WorkoutEditDialog(
            initialSession = sessionToEdit,
            availableTags = availableTags,
            onDismiss = { showEditDialog = false },
            onSave = { updatedSession ->
                onEditWorkout(updatedSession)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun WorkoutEditDialog(
    initialSession: WorkoutSessionUi,
    availableTags: List<WorkoutTagUi>,
    onDismiss: () -> Unit,
    onSave: (WorkoutSessionUi) -> Unit
) {
    var title by remember { mutableStateOf(initialSession.title) }
    var date by remember { mutableStateOf(initialSession.date) }
    var time by remember { mutableStateOf(initialSession.time) }
    var duration by remember { mutableStateOf(initialSession.duration) }
    var tag by remember { mutableStateOf(initialSession.tag) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редактировать тренировку") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedDropdownMenu(
                    label = "Тег",
                    items = availableTags,
                    selectedItem = tag,
                    itemLabel = { it.name },
                    onItemSelected = { tag = it },
                    placeholder = "Без тега"
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val newSession = WorkoutSessionUi(
                        id = initialSession.id,
                        title = title.ifBlank { "Без названия" },
                        date = date,
                        time = time,
                        duration = duration,
                        tag = tag,
                        isSelected = initialSession.isSelected
                    )
                    onSave(newSession)
                }
            ) {
                Text("Сохранить", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = MaterialTheme.colorScheme.secondary)
            }
        }
    )
}


@Preview
@Composable
fun WorkoutHistoryScreenPreview() {
    KeepSafeProjectTheme {
        WorkoutHistoryScreen(
            workouts = listOf(
                WorkoutSessionUi(
                    id = "",
                    title = "Workout111111111111111111111111111111111111111",
                    date = "01.01.2000",
                    time = "00:00",
                    duration = "00:00:00",
                    tag = WorkoutTagUi("t1", "Общая", "#009951", false)
                ),
                WorkoutSessionUi(
                    id = "",
                    title = "Workout2",
                    date = "02.01.2000",
                    time = "00:00",
                    duration = "00:00:00",
                    tag = WorkoutTagUi("t2", "Силовая", "#C00F0C", false)
                )
            )
        )
    }
}
