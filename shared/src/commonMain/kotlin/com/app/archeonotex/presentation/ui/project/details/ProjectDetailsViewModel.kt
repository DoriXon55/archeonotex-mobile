package com.app.archeonotex.presentation.ui.project.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.project_archived_message
import archeonotex.shared.generated.resources.project_unarchived_message
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.domain.repository.report.ReportRepository
import com.app.archeonotex.domain.repository.site.SiteRepository
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.UiEvent
import com.app.archeonotex.presentation.components.showError
import com.app.archeonotex.presentation.ui.items.toUiItem
import com.app.archeonotex.presentation.ui.items.toUiItems
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProjectDetailsEvent {
    data object Deleted : ProjectDetailsEvent

    data class ReportGenerated(val reportId: String) : ProjectDetailsEvent
}

class ProjectDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    artifactRepository: ArtifactRepository,
    siteRepository: SiteRepository,
    private val projectRepository: ProjectRepository,
    private val reminderRepository: ReminderRepository,
    noteRepository: NoteRepository,
    private val reportRepository: ReportRepository,
    private val snackbar: SnackbarController,
) : ViewModel() {
    private val projectId = savedStateHandle.toRoute<Route.ProjectDetailsScreen>().projectId

    private val isGeneratingReport = MutableStateFlow(false)

    private val sites = combine(
        siteRepository.getSitesForProject(projectId),
        noteRepository.getNotesForProject(projectId),
        artifactRepository.getArtifactsForProject(projectId),
    ) { sites, notes, artifacts -> sites.toUiItems(notes, artifacts) }

    private val content = combine(
        flow = projectRepository.getProjectById(projectId),
        flow2 = sites,
        flow3 = reminderRepository.getActiveRemindersForProject(projectId),
        flow4 = reportRepository.getReportsForProject(projectId),
    ) { project, sites, reminder, reports ->
        ProjectDetailsState(
            isLoading = false,
            project = project,
            sites = sites,
            reminders = reminder.map { it.toUiItem() },
            reports = reports.map { it.toUiItem() },
        )
    }

    val state: StateFlow<ProjectDetailsState> = combine(content, isGeneratingReport) { state, generating ->
        state.copy(isGeneratingReport = generating)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProjectDetailsState(isLoading = true)
    )

    private val _events = Channel<ProjectDetailsEvent>(Channel.BUFFERED)
    val events: Flow<ProjectDetailsEvent> = _events.receiveAsFlow()

    private var isDeleting = false
    private var isArchiving = false

    fun onAction(action: ProjectDetailsAction)
    {
        when(action){
            ProjectDetailsAction.OnDeleteConfirm -> deleteProject()
            ProjectDetailsAction.OnGenerateReportClick -> generateReport()
            ProjectDetailsAction.OnArchiveToggle -> toggleArchive()
            is ProjectDetailsAction.OnReminderDismiss -> dismissReminder(action.reminderId)
        }
    }

    private fun generateReport() {
        if (!isGeneratingReport.compareAndSet(expect = false, update = true)) return
        viewModelScope.launch {
            val result = reportRepository.generateReport(projectId)
            isGeneratingReport.value = false
            when (result) {
                is Result.Success -> _events.send(ProjectDetailsEvent.ReportGenerated(result.data.id.toString()))
                is Result.Error -> snackbar.showError(result.error)
            }
        }
    }

    private fun deleteProject() {
        if (isDeleting) return
        isDeleting = true
        viewModelScope.launch {
            when (val result = projectRepository.deleteProject(projectId)) {
                is Result.Success -> {
                    reportRepository.deleteReportsForProject(projectId)
                    _events.send(ProjectDetailsEvent.Deleted)
                }
                is Result.Error -> {
                    isDeleting = false
                    snackbar.showError(result.error)
                }
            }
        }
    }


    private fun toggleArchive() {
        val project = state.value.project ?: return
        if (isArchiving) return
        isArchiving = true
        viewModelScope.launch {
            val archive = !project.isArchived
            when (val result = projectRepository.updateProject(project.copy(isArchived = archive))) {
                is Result.Success -> snackbar.send(
                    UiEvent.ShowSnackbar(
                        if (archive) Res.string.project_archived_message
                        else Res.string.project_unarchived_message
                    )
                )
                is Result.Error -> snackbar.showError(result.error)
            }
            isArchiving = false
        }
    }

    private fun dismissReminder(id: String){
        viewModelScope.launch {
            reminderRepository.dismissReminder(id)
        }
    }
}