package com.app.archeonotex.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.project_details_empty_reminders
import archeonotex.shared.generated.resources.project_details_section_reminders
import com.app.archeonotex.presentation.components.projects.PermitCard
import com.app.archeonotex.presentation.components.reminders.reminderItems
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.project.details.ProjectDetailsState
import org.jetbrains.compose.resources.stringResource

@Composable
fun OverviewTab(
    state: ProjectDetailsState,
    onEditReminder: (String) -> Unit,
    onReminderDismiss: (reminderId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val permitProject = state.project?.takeIf { p ->
        listOf(p.permitNumber, p.permitIssuedAt, p.permitExpiresAt, p.reportDeadlineAt)
            .any { it != null }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = AppTheme.spacing.screenHorizontal,
            end = AppTheme.spacing.screenHorizontal,
            top = 12.dp,
            bottom = 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (permitProject != null) {
            item {
                PermitCard(
                    permitNumber = permitProject.permitNumber,
                    issuedAt = permitProject.permitIssuedAt?.toString(),
                    validUntil = permitProject.permitExpiresAt?.toString(),
                    reportDeadline = permitProject.reportDeadlineAt?.toString()
                )
            }
        }
        item {
            Text(
                text = stringResource(Res.string.project_details_section_reminders),
                style = MaterialTheme.typography.titleMedium
            )
        }
        if (state.reminders.isEmpty()) {
            item { Text(stringResource(Res.string.project_details_empty_reminders)) }
        } else {
            reminderItems(
                reminders = state.reminders,
                onDismiss = onReminderDismiss,
                onReminderClick = onEditReminder
            )
        }
    }
}