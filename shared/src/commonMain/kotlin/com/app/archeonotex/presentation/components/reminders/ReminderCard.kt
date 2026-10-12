package com.app.archeonotex.presentation.components.reminders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.reminder_type_custom
import archeonotex.shared.generated.resources.reminder_type_permit_expiry
import archeonotex.shared.generated.resources.reminder_type_report_deadline
import com.app.archeonotex.domain.model.ReminderType
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ReminderUiItem
import org.jetbrains.compose.resources.stringResource

@Composable
fun ReminderCard(
    reminderUiItem: ReminderUiItem,
    onDismiss: () -> Unit,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(AppTheme.spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = false,
                onCheckedChange = { onDismiss() }
            )
            Column(
                modifier = Modifier.padding(start = AppTheme.spacing.small)
            ) {
                Text(
                    text = reminderUiItem.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = reminderUiItem.type.displayName(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReminderType.displayName(): String = stringResource(
    when (this) {
        ReminderType.PERMIT_EXPIRY -> Res.string.reminder_type_permit_expiry
        ReminderType.REPORT_DEADLINE -> Res.string.reminder_type_report_deadline
        ReminderType.CUSTOM -> Res.string.reminder_type_custom
    }
)