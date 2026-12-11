package com.app.archeonotex.presentation.components.forms

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_cancel
import archeonotex.shared.generated.resources.common_clear_date
import archeonotex.shared.generated.resources.common_ok
import com.app.archeonotex.presentation.theme.tabularNumbers
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource

@Composable
fun ArcheoDateField(
    value: LocalDate?,
    onValueChange: (LocalDate?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }

    val colors = MaterialTheme.colorScheme
    val contentColor = if (isError) colors.error else colors.onSurfaceVariant

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value?.toDisplayString().orEmpty(),
            onValueChange = {},
            enabled = false,
            label = { Text(text = label) },
            isError = isError,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.tabularNumbers,
            trailingIcon = {
                if (value != null) {
                    IconButton(onClick = { onValueChange(null) }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(Res.string.common_clear_date)
                        )
                    }
                } else {
                    Icon(imageVector = Icons.Outlined.CalendarToday, contentDescription = null)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClickLabel = label) { showPicker = true },
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = colors.onSurface,
                disabledBorderColor = if (isError) colors.error else colors.outline,
                disabledLabelColor = contentColor,
                disabledTrailingIconColor = contentColor,
                disabledContainerColor = colors.surface
            )
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = colors.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }

    if (showPicker) {
        ArcheoDatePickerDialog(
            initialDate = value,
            onDismiss = { showPicker = false },
            onConfirm = { picked ->
                showPicker = false
                onValueChange(picked)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArcheoDatePickerDialog(
    initialDate: LocalDate?,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate?.toPickerMillis()
    )
    val selectedMillis = pickerState.selectedDateMillis

    DatePickerDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        confirmButton = {
            TextButton(
                onClick = { selectedMillis?.let { onConfirm(it.toLocalDate()) } },
                enabled = selectedMillis != null
            ) {
                Text(text = stringResource(Res.string.common_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.common_cancel))
            }
        }
    ) {
        DatePicker(state = pickerState)
    }
}

private val EpochDate = LocalDate(1970, 1, 1)
private const val MillisPerDay = 86_400_000L

private fun LocalDate.toPickerMillis(): Long = EpochDate.daysUntil(this) * MillisPerDay

private fun Long.toLocalDate(): LocalDate =
    EpochDate.plus(floorDiv(MillisPerDay).toInt(), DateTimeUnit.DAY)

private fun LocalDate.toDisplayString(): String {
    val parts = toString().split('-')
    return if (parts.size == 3) "${parts[2]}.${parts[1]}.${parts[0]}" else toString()
}