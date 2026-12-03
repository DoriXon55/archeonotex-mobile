package com.app.archeonotex.presentation.ui.project

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.presentation.components.UiEvent
import com.app.archeonotex.presentation.ui.items.toUiItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn


class ProjectViewModel(
    private val projectRepository: ProjectRepository,
    private val userRepository: UserRepository
) : ViewModel(){
    private val eventChannel = Channel<UiEvent>()
    val uiEvent = eventChannel.receiveAsFlow()

    private val showArchived = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ProjectState> = showArchived
        .flatMapLatest { archived ->
            val projects = if (archived) projectRepository.getArchivedProjects()
            else projectRepository.getAllProjects()
            projects.map { list ->
                ProjectState(
                    isLoading = false,
                    showArchived = archived,
                    projects = list
                        .sortedByDescending { it.updatedAt }
                        .map { it.toUiItem() }
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProjectState(isLoading = true)
        )

    fun onAction(action: ProjectAction)
    {
        when(action)
        {
            is ProjectAction.OnFilterChange -> showArchived.value = action.archived
            is ProjectAction.AddProject -> {}
            is ProjectAction.OnProjectClick -> {}
        }
    }
}