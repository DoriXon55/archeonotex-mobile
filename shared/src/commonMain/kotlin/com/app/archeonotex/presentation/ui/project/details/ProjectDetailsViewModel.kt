package com.app.archeonotex.presentation.ui.project.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.presentation.ui.items.toUiItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ProjectDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    artifactRepository: ArtifactRepository,
    projectRepository: ProjectRepository,
    private val reminderRepository: ReminderRepository,
    noteRepository: NoteRepository
) : ViewModel() {

    private val projectId: String = checkNotNull(savedStateHandle["projectId"])
    private val _selectedTab = MutableStateFlow(0)


    val state: StateFlow<ProjectDetailsState> = combine(
        flow = projectRepository.getProjectById(projectId),
        flow2 = noteRepository.getNotesForProject(projectId),
        flow3 = artifactRepository.getArtifactsForProject(projectId),
        flow4 = _selectedTab
    ) { project, notes, artifacts, tabIndex ->
        ProjectDetailsState(
            isLoading = false,
            project = project,
            notes = notes.map { it.toUiItem() },
            artifacts = artifacts.map { it.toUiItem() },
            selectedTabIndex = tabIndex
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProjectDetailsState(isLoading = true)
    )

    fun onAction(action: ProjectDetailsAction)
    {
        when(action){
            //is ProjectDetailsViewModel.OnTabSelected -> _selectedTab.view = action.tabIndex
            else -> {}
        }
    }




}