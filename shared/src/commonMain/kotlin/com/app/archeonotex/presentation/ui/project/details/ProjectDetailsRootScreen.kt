package com.app.archeonotex.presentation.ui.project.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.archeonotex.presentation.components.ObserveAsEvents
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProjectDetailsRootScreen(
    onNavigateToSiteScreen: (String) -> Unit,
    onNavigateToCreateSiteScreen: () -> Unit,
    onNavigateToCreateReminderScreen: () -> Unit,
    onEditReminder: (String) -> Unit,
    onEditProject: () -> Unit,
    onNavigateToReportScreen: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ProjectDetailsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            ProjectDetailsEvent.Deleted -> onNavigateBack()
            is ProjectDetailsEvent.ReportGenerated -> onNavigateToReportScreen(event.reportId)
        }
    }

    ProjectDetailsScreen(
        state = state,
        onAction = viewModel::onAction,
        onEditProject = onEditProject,
        onSiteClick = onNavigateToSiteScreen,
        onAddSite = onNavigateToCreateSiteScreen,
        onAddReminder = onNavigateToCreateReminderScreen,
        onEditReminder = onEditReminder,
        onReportClick = onNavigateToReportScreen,
        onNavigateBack = onNavigateBack,
    )

}