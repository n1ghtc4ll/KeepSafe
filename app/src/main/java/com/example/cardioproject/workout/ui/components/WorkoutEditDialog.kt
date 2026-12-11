package com.example.cardioproject.workout.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.cardioproject.core.common.presentation.model.WorkoutTagUi
import com.example.cardioproject.core.ui.components.OutlinedDropdownMenu
import com.example.cardioproject.core.ui.theme.spacing
import com.example.cardioproject.workout.presentation.model.WorkoutSessionUi

@Composable
fun WorkoutEditDialog(
    initialSession: WorkoutSessionUi,
    availableTags: List<WorkoutTagUi>,
    onDismiss: () -> Unit,
    onSave: (WorkoutSessionUi) -> Unit
) {
    var title by remember { mutableStateOf(initialSession.title) }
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
                    onSave(initialSession.copy(title = title.ifBlank { "Без названия" }, tag = tag))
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