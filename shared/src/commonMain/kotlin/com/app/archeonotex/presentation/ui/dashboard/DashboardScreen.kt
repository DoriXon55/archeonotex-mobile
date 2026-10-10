package com.app.archeonotex.presentation.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.dashboard_avatar_description
import archeonotex.shared.generated.resources.dashboard_greeting
import archeonotex.shared.generated.resources.dashboard_greeting_anonymous
import archeonotex.shared.generated.resources.dashboard_new_project
import archeonotex.shared.generated.resources.dashboard_recent_projects
import archeonotex.shared.generated.resources.dashboard_reminders
import archeonotex.shared.generated.resources.dashboard_subtitle
import archeonotex.shared.generated.resources.ic_fast_data
import com.app.archeonotex.presentation.components.ProjectList
import com.app.archeonotex.presentation.components.ReminderList
import com.app.archeonotex.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Tło, snackbar i dolny pasek zapewnia główny Scaffold w AppNavigation - ekran jest tylko treścią.
//
// Dwa rodzaje "wyjść" ekranu:
//  - onAction: rzeczy, którymi zajmuje się ViewModel (odrzucenie przypomnienia, synchronizacja),
//  - onProjectClick / onCreateProjectClick: samo przejście do innego ekranu - ViewModel o tym nie wie.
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
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        DashboardHeader(username = state.username)

        Spacer(modifier = Modifier.height(AppTheme.spacing.large))

        SectionHeader(
            title = stringResource(Res.string.dashboard_recent_projects),
            actionLabel = stringResource(Res.string.dashboard_new_project),
            onActionClick = onCreateProjectClick
        )
        ProjectList(
            projects = state.recentProjects,
            onProjectClick = onProjectClick
        )

        Spacer(modifier = Modifier.height(AppTheme.spacing.extraLarge))

        SectionHeader(title = stringResource(Res.string.dashboard_reminders))
        ReminderList(
            reminders = state.activeReminders,
            onDismiss = { reminderId -> onAction(DashboardAction.OnDismissReminderClick(reminderId)) },
            modifier = Modifier.padding(horizontal = AppTheme.spacing.screenHorizontal)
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
                horizontal = AppTheme.spacing.screenHorizontal,
                vertical = AppTheme.spacing.medium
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
                .size(AppTheme.spacing.giant)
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
            .padding(horizontal = AppTheme.spacing.screenHorizontal)
            .padding(bottom = AppTheme.spacing.small),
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