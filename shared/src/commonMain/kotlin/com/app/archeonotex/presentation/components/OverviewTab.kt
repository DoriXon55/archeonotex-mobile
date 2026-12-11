package com.app.archeonotex.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.project_details_empty_reminders
import archeonotex.shared.generated.resources.project_details_section_reminders
import com.app.archeonotex.presentation.components.projects.PermitCard
import com.app.archeonotex.presentation.components.reminders.reminderGroup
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
    val spacing = AppTheme.spacing
    val permitProject = state.project?.takeIf { p ->
        listOf(p.permitNumber, p.permitIssuedAt, p.permitExpiresAt, p.reportDeadlineAt)
            .any { it != null }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = spacing.screenHorizontal,
            end = spacing.screenHorizontal,
            top = spacing.large,
            bottom = spacing.large
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.small)
    ) {
        if (permitProject != null) {
            item(key = "permit") {
                PermitCard(
                    permitNumber = permitProject.permitNumber,
                    issuedAt = permitProject.permitIssuedAt?.let(::displayDate),
                    validUntil = permitProject.permitExpiresAt?.let(::displayDate),
                    reportDeadline = permitProject.reportDeadlineAt?.let(::displayDate)
                )
            }
        }
        item(key = "reminders-header") {
            ListSectionHeader(
                title = stringResource(Res.string.project_details_section_reminders),
                count = state.reminders.size.takeIf { it > 0 },
                modifier = Modifier.padding(top = if (permitProject != null) spacing.large else spacing.default)
            )
        }
        if (state.reminders.isEmpty()) {
            item(key = "reminders-empty") {
                Text(
                    text = stringResource(Res.string.project_details_empty_reminders),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            reminderGroup(
                reminders = state.reminders,
                onDismiss = onReminderDismiss,
                onReminderClick = onEditReminder
            )
        }
    }
}

private fun displayDate(value: Any): String {
    val text = value.toString()
    val parts = text.split('-')
    return if (parts.size == 3) "${parts[2]}.${parts[1]}.${parts[0]}" else text
}