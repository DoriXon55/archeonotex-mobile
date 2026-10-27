package com.app.archeonotex.presentation.ui.project.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import com.app.archeonotex.presentation.ui.items.toUiItem
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProjectDetailsEvent {
    data object Deleted : ProjectDetailsEvent
}

class ProjectDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    artifactRepository: ArtifactRepository,
    private val projectRepository: ProjectRepository,
    private val reminderRepository: ReminderRepository,
    noteRepository: NoteRepository,
    private val snackbar: SnackbarController,
) : ViewModel() {
    private val projectId = savedStateHandle.toRoute<Route.ProjectDetailsScreen>().projectId


    val state: StateFlow<ProjectDetailsState> = combine(
        flow = projectRepository.getProjectById(projectId),
        flow2 = noteRepository.getNotesForProject(projectId),
        flow3 = artifactRepository.getArtifactsForProject(projectId),
        flow4 = reminderRepository.getActiveRemindersForProject(projectId)
    ) { project, notes, artifacts, reminder ->
        ProjectDetailsState(
            isLoading = false,
            project = project,
            notes = notes.map { it.toUiItem() },
            artifacts = artifacts.map { it.toUiItem() },
            reminders = reminder.map { it.toUiItem() }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProjectDetailsState(isLoading = true)
    )

    private val _events = Channel<ProjectDetailsEvent>(Channel.BUFFERED)
    val events: Flow<ProjectDetailsEvent> = _events.receiveAsFlow()

    private var isDeleting = false

    fun onAction(action: ProjectDetailsAction)
    {
        when(action){
            ProjectDetailsAction.OnArchiveClick -> {} // TODO
            ProjectDetailsAction.OnDeleteConfirm -> deleteProject()
            is ProjectDetailsAction.OnReminderDismiss -> dismissReminder(action.reminderId)
        }
    }

    private fun deleteProject() {
        if (isDeleting) return
        isDeleting = true
        viewModelScope.launch {
            when (val result = projectRepository.deleteProject(projectId)) {
                is Result.Success -> _events.send(ProjectDetailsEvent.Deleted)
                is Result.Error -> {
                    isDeleting = false
                    snackbar.showError(result.error)
                }
            }
        }
    }

    private fun dismissReminder(id: String){
        viewModelScope.launch {
            reminderRepository.dismissReminder(id)
        }
    }





}