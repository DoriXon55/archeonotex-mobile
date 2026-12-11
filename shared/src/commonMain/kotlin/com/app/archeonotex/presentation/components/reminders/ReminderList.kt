package com.app.archeonotex.presentation.components.reminders

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import com.app.archeonotex.presentation.components.ListCard
import com.app.archeonotex.presentation.ui.items.ReminderUiItem

fun LazyListScope.reminderItems(
    reminders: List<ReminderUiItem>,
    onDismiss: (reminderId: String) -> Unit,
    onReminderClick: ((reminderId: String) -> Unit)? = null,
    itemModifier: Modifier = Modifier,
) {
    items(reminders, key = { it.id.toString() }) { reminder ->
        ReminderCard(
            reminderUiItem = reminder,
            onDismiss = { onDismiss(reminder.id.toString()) },
            onClick = onReminderClick?.let { click -> { click(reminder.id.toString()) } },
            modifier = itemModifier.animateItem()
        )
    }
}

fun LazyListScope.reminderGroup(
    reminders: List<ReminderUiItem>,
    onDismiss: (reminderId: String) -> Unit,
    onReminderClick: ((reminderId: String) -> Unit)? = null,
    modifier: Modifier = Modifier,
    key: Any = "reminder-group",
) {
    if (reminders.isEmpty()) return
    item(key = key) {
        ListCard(
            items = reminders,
            itemKey = { it.id.toString() },
            modifier = modifier
        ) { reminder ->
            ReminderRow(
                reminderUiItem = reminder,
                onDismiss = { onDismiss(reminder.id.toString()) },
                onClick = onReminderClick?.let { click -> { click(reminder.id.toString()) } }
            )
        }
    }
}