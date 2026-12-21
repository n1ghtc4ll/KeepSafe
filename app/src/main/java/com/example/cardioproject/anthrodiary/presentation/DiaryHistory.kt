package com.example.cardioproject.anthrodiary.presentation

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cardioproject.core.ui.components.AppThemeTopBar
import com.example.cardioproject.core.ui.theme.KeepSafeProjectTheme
import com.example.cardioproject.core.ui.theme.inputBackground
import com.example.cardioproject.core.ui.theme.spacing

// ---------- Data models ----------

data class AnthroMeasurementInput(
    val weight: String = "",
    val chest: String = "",
    val waist: String = "",
    val hips: String = "",
    val biceps: String = "",
)

data class PreviousAnthroRecord(
    val date: String,
    val weight: String,
    val chest: String,
    val waist: String,
    val hips: String,
    val biceps: String,
)

enum class BottomNavTab { HOME, WORKOUT_HISTORY, MEASUREMENTS_DIARY }

data class AnthroDiaryUiState(
    val currentDate: String = "--/--/----",
    val input: AnthroMeasurementInput = AnthroMeasurementInput(),
    val previousRecord: PreviousAnthroRecord? = PreviousAnthroRecord(
        date = "XX.XX.XXXX",
        weight = "###",
        chest = "###",
        waist = "###",
        hips = "###",
        biceps = "###",
    ),
    val selectedTab: BottomNavTab = BottomNavTab.MEASUREMENTS_DIARY,
)

// ---------- Screen ----------

@Composable
fun AnthroDiaryScreen(
    state: AnthroDiaryUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onBackClick: () -> Unit = {},
    onWeightChange: (String) -> Unit = {},
    onChestChange: (String) -> Unit = {},
    onWaistChange: (String) -> Unit = {},
    onHipsChange: (String) -> Unit = {},
    onBicepsChange: (String) -> Unit = {},
    onSaveClick: () -> Unit = {},
) {
    Scaffold(
        topBar = { AnthroDiaryTopBar(currentDate = state.currentDate, onBackClick = onBackClick) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + MaterialTheme.spacing.small,
                bottom = padding.calculateBottomPadding() + MaterialTheme.spacing.extraLarge,
                start = MaterialTheme.spacing.medium,
                end = MaterialTheme.spacing.medium
            ),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
        ) {
            item {
                MeasurementInputCard(
                    input = state.input,
                    onWeightChange = onWeightChange,
                    onChestChange = onChestChange,
                    onWaistChange = onWaistChange,
                    onHipsChange = onHipsChange,
                    onBicepsChange = onBicepsChange
                )
            }
            item { SaveButton(onClick = onSaveClick) }
            state.previousRecord?.let { record ->
                item {
                    PreviousRecordCard(record = record)
                }
            }
        }
    }
}

// ---------- Components ----------

@Composable
private fun AnthroDiaryTopBar(currentDate: String, onBackClick: () -> Unit) {
    AppThemeTopBar(
        onBackClick = onBackClick,
        title = {
            Column {
                Text(
                    text = "Антропометрический дневник",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = currentDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Composable
private fun MeasurementInputCard(
    input: AnthroMeasurementInput,
    onWeightChange: (String) -> Unit,
    onChestChange: (String) -> Unit,
    onWaistChange: (String) -> Unit,
    onHipsChange: (String) -> Unit,
    onBicepsChange: (String) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.mediumSmall,
                vertical = MaterialTheme.spacing.small
            )
        ) {
            MeasurementInputRow(
                label = "Вес",
                unit = "кг",
                value = input.weight,
                onValueChange = onWeightChange
            )
            MeasurementInputRow(
                label = "Обхват груди",
                unit = "см",
                value = input.chest,
                onValueChange = onChestChange
            )
            MeasurementInputRow(
                label = "Обхват талии",
                unit = "см",
                value = input.waist,
                onValueChange = onWaistChange
            )
            MeasurementInputRow(
                label = "Обхват бедер",
                unit = "см",
                value = input.hips,
                onValueChange = onHipsChange
            )
            MeasurementInputRow(
                label = "Обхват бицепса",
                unit = "см",
                value = input.biceps,
                onValueChange = onBicepsChange,
                isLast = true
            )
        }
    }
}

@Composable
private fun MeasurementInputRow(
    label: String,
    unit: String,
    value: String,
    onValueChange: (String) -> Unit,
    isLast: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.size(width = 64.dp, height = 48.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .background(
                                    MaterialTheme.colorScheme.inputBackground,
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = MaterialTheme.spacing.extraSmall),
                            contentAlignment = Alignment.Center
                        ) {
                            innerTextField()
                        }
                    }
                }
            )
            Spacer(Modifier.width(MaterialTheme.spacing.small))
            Text(
                text = unit,
                modifier = Modifier.width(24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
    if (!isLast) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
    }
}

@Composable
private fun SaveButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(vertical = MaterialTheme.spacing.small)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = "Записать",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Composable
private fun PreviousRecordCard(record: PreviousAnthroRecord) {
    var expanded by rememberSaveable { mutableStateOf(true) }

    Card(
        colors = CardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = if (expanded) "Свернуть" else "Развернуть") {
                    expanded = !expanded
                }.padding(MaterialTheme.spacing.mediumSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            Text(
                text = "Предыдущая запись",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = record.date,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (expanded) {
            Column(
                modifier = Modifier.padding(
                    horizontal = MaterialTheme.spacing.mediumSmall
                )
            ) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 1.dp
                )
                PreviousRecordRow(label = "Вес", value = record.weight)
                PreviousRecordRow(label = "Обхват груди", value = record.chest)
                PreviousRecordRow(label = "Обхват талии", value = record.waist)
                PreviousRecordRow(label = "Обхват бедер", value = record.hips)
                PreviousRecordRow(
                    label = "Обхват бицепса",
                    value = record.biceps,
                    isLast = true
                )
            }
        }
    }
}

@Composable
private fun PreviousRecordRow(label: String, value: String, isLast: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacing.mediumSmall),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(text = value, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
    if (!isLast) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AnthroDiaryScreenPreview() {
    var state by remember {
        mutableStateOf(AnthroDiaryUiState(input = AnthroMeasurementInput(weight = "105,5")))
    }

    KeepSafeProjectTheme() {
        AnthroDiaryScreen(
            state = state,
            onWeightChange = { state = state.copy(input = state.input.copy(weight = it)) },
            onChestChange = { state = state.copy(input = state.input.copy(chest = it)) },
            onWaistChange = { state = state.copy(input = state.input.copy(waist = it)) },
            onHipsChange = { state = state.copy(input = state.input.copy(hips = it)) },
            onBicepsChange = { state = state.copy(input = state.input.copy(biceps = it)) },
        )
    }
}