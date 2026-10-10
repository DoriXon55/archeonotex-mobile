package com.app.archeonotex.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ReminderUiItem

@Composable
fun ReminderList(
    reminders: List<ReminderUiItem>,
    onDismiss: (reminderId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)
    ) {
        reminders.forEach { reminder ->
            key(reminder.id.toString()) {
                ReminderCard(
                    reminderUiItem = reminder,
                    onDismiss = { onDismiss(reminder.id.toString()) }
                )
            }
        }
    }
}