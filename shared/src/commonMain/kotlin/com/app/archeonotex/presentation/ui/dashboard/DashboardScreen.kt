package com.app.archeonotex.presentation.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.dashboard_avatar_description
import archeonotex.shared.generated.resources.dashboard_greeting
import archeonotex.shared.generated.resources.dashboard_greeting_anonymous
import archeonotex.shared.generated.resources.dashboard_new_project
import archeonotex.shared.generated.resources.dashboard_recent_projects
import archeonotex.shared.generated.resources.dashboard_reminders
import archeonotex.shared.generated.resources.dashboard_subtitle
import archeonotex.shared.generated.resources.ic_fast_data
import com.app.archeonotex.presentation.components.projects.ProjectList
import com.app.archeonotex.presentation.components.reminders.reminderItems
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.AppTheme.spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DashboardScreen(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
    onProjectClick: (projectId: String) -> Unit,
    onCreateProjectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        DashboardContent(
            state = state,
            onAction = onAction,
            onProjectClick = onProjectClick,
            onCreateProjectClick = onCreateProjectClick,
            modifier = modifier
        )
    }
}

@Composable
private fun DashboardContent(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
    onProjectClick: (projectId: String) -> Unit,
    onCreateProjectClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val reminderModifier = Modifier.padding(
        horizontal = spacing.screenHorizontal,
        vertical = 4.dp
    )
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = spacing.large)
    ) {
        item { DashboardHeader(username = state.username) }
        item { Spacer(Modifier.height(spacing.large)) }
        item {
            SectionHeader(
                title = stringResource(Res.string.dashboard_recent_projects),
                actionLabel = stringResource(Res.string.dashboard_new_project),
                onActionClick = onCreateProjectClick
            )
        }
        item { ProjectList(projects = state.recentProjects, onProjectClick = onProjectClick) }
        item { Spacer(Modifier.height(spacing.extraLarge)) }
        item { SectionHeader(title = stringResource(Res.string.dashboard_reminders)) }
        reminderItems(
            reminders = state.activeReminders,
            onDismiss = { onAction(DashboardAction.OnDismissReminderClick(it)) },
            itemModifier = reminderModifier
        )
    }
}

@Composable
private fun DashboardHeader(
    username: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = spacing.screenHorizontal,
                vertical = spacing.medium
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = username?.takeIf { it.isNotBlank() }
                    ?.let { stringResource(Res.string.dashboard_greeting, it) }
                    ?: stringResource(Res.string.dashboard_greeting_anonymous),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = stringResource(Res.string.dashboard_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Image(
            // TODO: docelowy avatar / inicjały zamiast ikony z onboardingu
            painter = painterResource(resource = Res.drawable.ic_fast_data),
            contentDescription = stringResource(Res.string.dashboard_avatar_description),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(spacing.giant)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenHorizontal)
            .padding(bottom = spacing.small),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
        if (actionLabel != null) {
            TextButton(onClick = onActionClick) {
                Text(text = actionLabel)
            }
        }
    }
}

@Preview
@Composable
private fun DashboardScreenPreview() {
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DashboardScreen(
                state = DashboardState(username = "Anna", isLoading = false),
                onAction = {},
                onProjectClick = {},
                onCreateProjectClick = {}
            )
        }
    }
}