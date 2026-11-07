package com.app.archeonotex.presentation.ui.site.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.site.SiteRepository
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import com.app.archeonotex.presentation.ui.items.toUiItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SiteDetailsEvent {
    data object Deleted : SiteDetailsEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class SiteDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val siteRepository: SiteRepository,
    projectRepository: ProjectRepository,
    noteRepository: NoteRepository,
    artifactRepository: ArtifactRepository,
    private val preferences: AppPreferences,
    private val snackbar: SnackbarController,
) : ViewModel() {

    private val siteId = savedStateHandle.toRoute<Route.SiteDetailsScreen>().siteId

    private val isDeleting = MutableStateFlow(false)

    private val site = siteRepository.getSiteById(siteId)

    private val projectName: Flow<String?> = site.flatMapLatest { site ->
        if (site == null) flowOf(null)
        else projectRepository.getProjectById(site.projectId.toString()).map { it?.name }
    }

    val state: StateFlow<SiteDetailsState> = combine(
        site,
        projectName,
        noteRepository.getNotesForSite(siteId),
        artifactRepository.getArtifactsForSite(siteId),
        isDeleting,
    ) { site, projectName, notes, artifacts, deleting ->
        SiteDetailsState(
            isLoading = false,
            site = site,
            projectName = projectName,
            notes = notes.map { it.toUiItem() },
            artifacts = artifacts.map { it.toUiItem() },
            isDeleting = deleting,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SiteDetailsState(isLoading = true),
    )

    private val _events = Channel<SiteDetailsEvent>(Channel.BUFFERED)
    val events: Flow<SiteDetailsEvent> = _events.receiveAsFlow()

    init {
        preferences.lastSiteId = siteId
    }

    fun onAction(action: SiteDetailsAction) {
        when (action) {
            SiteDetailsAction.OnDeleteConfirm -> delete()
        }
    }

    private fun delete() {
        if (!isDeleting.compareAndSet(expect = false, update = true)) return
        viewModelScope.launch {
            when (val result = siteRepository.deleteSite(siteId)) {
                is Result.Success -> {
                    if (preferences.lastSiteId == siteId) preferences.lastSiteId = null
                    _events.send(SiteDetailsEvent.Deleted)
                }
                is Result.Error -> {
                    isDeleting.value = false
                    snackbar.showError(result.error)
                }
            }
        }
    }
}