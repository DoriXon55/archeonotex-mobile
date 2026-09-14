package com.app.archeonotex.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.dashboard.DashboardAction
import com.app.archeonotex.presentation.ui.dashboard.model.ReminderUiItem


@Composable
fun ReminderList(
    reminders: List<ReminderUiItem>,
    onAction: (DashboardAction) -> Unit,
    modifier: Modifier = Modifier
)
{
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)
    ){
        reminders.forEach {
            reminder ->
            ReminderCard(
                reminder,
                onClick = {},
            )
        }
    }
}