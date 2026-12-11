package com.app.archeonotex.presentation.components.forms

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.app.archeonotex.presentation.ui.items.SiteOption

@Composable
fun SiteSelectField(
    selectedId: String?,
    options: List<SiteOption>,
    onSelect: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val canChoose = enabled && options.size > 1
    val selectedLabel = options.firstOrNull { it.id == selectedId }?.label.orEmpty()

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            enabled = false,
            label = { Text(text = label) },
            singleLine = true,
            trailingIcon = if (canChoose) {
                { Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null) }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = canChoose, role = Role.Button, onClickLabel = label) { expanded = true },
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = colors.onSurface,
                disabledBorderColor = colors.outline,
                disabledLabelColor = colors.onSurfaceVariant,
                disabledTrailingIconColor = colors.onSurfaceVariant,
                disabledContainerColor = colors.surface,
            )
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                val selected = option.id == selectedId
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = colors.onSurface
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(option.id)
                    }
                )
            }
        }
    }
}