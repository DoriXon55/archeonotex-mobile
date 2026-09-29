package com.app.archeonotex.presentation.ui.project
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.presentation.components.UiEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import com.app.archeonotex.presentation.ui.dashboard.model.toUiItem



class ProjectViewModel(
    private val projectRepository: ProjectRepository,
    private val userRepository: UserRepository
) : ViewModel(){
    private val eventChannel = Channel<UiEvent>()
    val uiEvent = eventChannel.receiveAsFlow()

    val state: StateFlow<ProjectState> = combine(
        projectRepository.getRecentProjects() // TODO zmienic na w miare wszystkie projekty
    ){
        projects ->
        ProjectState(
            isLoading = false,
            projects = projects.map { it.toUiItem() }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProjectState(isLoading = true)
    )

    fun onAction(action: ProjectAction)
    {
        when(action)
        {
            is ProjectAction.AddProject -> {}
            is ProjectAction.OnProjectClick -> {}
            else -> {}
        }
    }




}