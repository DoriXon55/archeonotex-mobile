package com.app.archeonotex.presentation.ui.project.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.ui.items.toUiItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProjectDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    artifactRepository: ArtifactRepository,
    projectRepository: ProjectRepository,
    private val reminderRepository: ReminderRepository,
    noteRepository: NoteRepository,
) : ViewModel() {
    private val projectId = savedStateHandle.toRoute<Route.ProjectDetailsScreen>().projectId


    val state: StateFlow<ProjectDetailsState> = combine(
        flow = projectRepository.getProjectById(projectId),
        flow2 = noteRepository.getNotesForProject(projectId),
        flow3 = artifactRepository.getArtifactsForProject(projectId),
        flow4 = reminderRepository.getRemindersForProject(projectId)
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

    fun onAction(action: ProjectDetailsAction)
    {
        when(action){
            ProjectDetailsAction.OnArchiveClick -> {} // TODO
            ProjectDetailsAction.OnDeleteConfirm -> {} // TODO
            is ProjectDetailsAction.OnReminderDismiss -> dismissReminder(action.reminderId)
        }
    }

    private fun dismissReminder(id: String){
        viewModelScope.launch {
            reminderRepository.dismissReminder(id)
        }
    }





}