package com.example.cardioproject.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardioproject.core.ui.theme.KeepSafeProjectTheme
import com.example.cardioproject.core.ui.theme.TabataPhaseColorsPalette
import com.example.cardioproject.core.ui.theme.spacing
import java.util.Locale

@Composable
fun EditableTabataRow(
    label: String,
    value: Int,
    isReadOnly: Boolean,
    isTimeField: Boolean,
    colorHex: Long? = null,
    onValueChange: (Int) -> Unit,
    onColorChange: (Long) -> Unit
) {
    var showColorPicker by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            if (colorHex != null) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(colorHex))
                        .clickable(enabled = !isReadOnly, onClick = { showColorPicker = true })
                )
            }

            Box(
                modifier = Modifier
                    .size(width = if (isTimeField) 100.dp else 64.dp, height = 30.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerLowest,
                        RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isTimeField) {
                    val minutes = value / 60
                    val seconds = value % 60

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TabataNumberInput(
                            value = minutes,
                            maxDigits = 3,
                            padWithZero = true,
                            isReadOnly = isReadOnly,
                            modifier = Modifier.width(36.dp),
                            onValueChange = { newMinutes ->
                                onValueChange(newMinutes * 60 + seconds)
                            }
                        )

                        Text(
                            text = ":",
                            fontSize = 18.sp,
                            color = if (isReadOnly) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.primary
                        )

                        TabataNumberInput(
                            value = seconds,
                            maxDigits = 2,
                            maxValue = 59,
                            padWithZero = true,
                            isReadOnly = isReadOnly,
                            modifier = Modifier.width(28.dp),
                            onValueChange = { newSeconds ->
                                onValueChange(minutes * 60 + newSeconds)
                            }
                        )
                    }
                } else {
                    TabataNumberInput(
                        value = value,
                        maxDigits = 3,
                        padWithZero = false,
                        isReadOnly = isReadOnly,
                        modifier = Modifier.fillMaxWidth(),
                        onValueChange = onValueChange
                    )
                }
            }
        }
    }

    if (showColorPicker && colorHex != null) {
        ColorPickerDialog(
            initialColor = colorHex,
            colorsPalette = TabataPhaseColorsPalette,
            onColorSelected = { selectedColorHex ->
                onColorChange(selectedColorHex)
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false }
        )
    }
}

@Composable
private fun TabataNumberInput(
    value: Int,
    maxDigits: Int,
    padWithZero: Boolean,
    isReadOnly: Boolean,
    modifier: Modifier = Modifier,
    maxValue: Int = Int.MAX_VALUE,
    onValueChange: (Int) -> Unit
) {
    fun formatValue(v: Int): String {
        return if (padWithZero)
            String.format(Locale.getDefault(), "%02d", v)
        else
            v.toString()
    }

    var isFocused by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf(formatValue(value)) }

    LaunchedEffect(value, isReadOnly) {
        if (isReadOnly || !isFocused) {
            text = formatValue(value)
        }
    }

    BasicTextField(
        value = text,
        onValueChange = { newText ->
            if (!isReadOnly) {
                val digits = newText.filter { it.isDigit() }.take(maxDigits)
                val parsed = (digits.toIntOrNull() ?: 0).coerceAtMost(maxValue)
                text = if (digits.isEmpty()) "" else parsed.toString()
                onValueChange(parsed)
            }
        },
        enabled = !isReadOnly,
        readOnly = isReadOnly,
        singleLine = true,
        textStyle = TextStyle(
            fontSize = 18.sp,
            color = if (isReadOnly) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = modifier.onFocusChanged { focusState ->
            isFocused = focusState.isFocused
            if (!isReadOnly) {
                text = if (focusState.isFocused) {
                    if (value == 0) "" else value.toString()
                } else {
                    formatValue(value)
                }
            }
        }
    )
}


@Preview(showBackground = true)
@Composable
fun EditableTabataRowPreview() {
    KeepSafeProjectTheme {
        EditableTabataRow(
            label = "Label1",
            value = 0,
            isReadOnly = false,
            isTimeField = true,
            colorHex = 0,
            onValueChange = { },
            onColorChange = { }
        )
    }
}
