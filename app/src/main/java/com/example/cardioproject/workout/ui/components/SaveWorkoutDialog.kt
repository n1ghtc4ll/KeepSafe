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
import androidx.compose.ui.tooling.preview.Preview
import com.example.cardioproject.core.common.presentation.model.WorkoutTagUi
import com.example.cardioproject.core.ui.components.OutlinedDropdownMenu
import com.example.cardioproject.core.ui.theme.KeepSafeProjectTheme
import com.example.cardioproject.core.ui.theme.TabataPhaseColorsPalette
import com.example.cardioproject.core.ui.theme.spacing

@Composable
fun SaveWorkoutDialog(
    initialTitle: String,
    initialTag: WorkoutTagUi?,
    availableTags: List<WorkoutTagUi>,
    onConfirmSave: (title: String, tag: WorkoutTagUi?) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedTitle by remember { mutableStateOf(initialTitle) }
    var selectedTag by remember { mutableStateOf(initialTag) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Завершить тренировку?",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall)
            ) {
                OutlinedTextField(
                    value = selectedTitle,
                    onValueChange = { selectedTitle = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedDropdownMenu(
                    label = "Тег",
                    items = availableTags,
                    selectedItem = selectedTag,
                    itemLabel = { it.name },
                    onItemSelected = { selectedTag = it },
                    placeholder = "Без тега"
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirmSave(selectedTitle, selectedTag) }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SaveWorkoutDialogPreview() {
    KeepSafeProjectTheme {
        SaveWorkoutDialog(
            initialTitle = "",
            initialTag = WorkoutTagUi(
                id = "",
                name = "Тег1",
                color = TabataPhaseColorsPalette.first().toString(),
                editable = true
            ),
            availableTags = emptyList(),
            onConfirmSave = { _, _ -> },
            onDismiss = { }
        )
    }
}
