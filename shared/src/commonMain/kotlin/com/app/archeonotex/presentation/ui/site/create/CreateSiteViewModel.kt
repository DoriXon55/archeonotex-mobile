package com.app.archeonotex.presentation.ui.site.create

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.create_site_locality_required
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.location.LocationProvider
import com.app.archeonotex.domain.model.Site
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.site.SiteRepository
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CreateSiteEvent {
    data class Created(val siteId: String) : CreateSiteEvent

    data object Saved : CreateSiteEvent

    data object Close : CreateSiteEvent
}

class CreateSiteViewModel(
    savedStateHandle: SavedStateHandle,
    private val siteRepository: SiteRepository,
    private val projectRepository: ProjectRepository,
    private val locationProvider: LocationProvider,
    private val snackbar: SnackbarController,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.CreateSiteScreen>()
    private val projectId = route.projectId
    private val editedSiteId = route.siteId

    private var editedSite: Site? = null

    private val _state = MutableStateFlow(
        CreateSiteState(
            isEditMode = editedSiteId != null,
            isLoading = true,
        )
    )
    val state: StateFlow<CreateSiteState> = _state.asStateFlow()

    private val _events = Channel<CreateSiteEvent>(Channel.BUFFERED)
    val events: Flow<CreateSiteEvent> = _events.receiveAsFlow()

    init {
        if (editedSiteId != null) loadSite(editedSiteId) else prefillFromProject()
    }

    fun onAction(action: CreateSiteAction) {
        when (action) {
            is CreateSiteAction.OnLocalityChange -> _state.update { it.copy(locality = action.value, localityError = null) }
            is CreateSiteAction.OnNameChange -> _state.update { it.copy(name = action.value) }
            is CreateSiteAction.OnLocalityNumberChange -> _state.update { it.copy(localityNumber = action.value) }
            is CreateSiteAction.OnAzpAreaChange -> _state.update { it.copy(azpArea = action.value) }
            is CreateSiteAction.OnAzpNumberChange -> _state.update { it.copy(azpNumber = action.value) }
            is CreateSiteAction.OnDescriptionChange -> _state.update { it.copy(description = action.value) }
            CreateSiteAction.OnAddLocationClick -> addLocation()
            CreateSiteAction.OnRemoveLocationClick -> _state.update { it.copy(location = null) }
            CreateSiteAction.OnSaveClick -> save()
        }
    }

    private fun save() {
        val current = _state.value
        if (current.isSaving || current.isLoading) return

        if (current.locality.isBlank()) {
            _state.update { it.copy(localityError = Res.string.create_site_locality_required) }
            return
        }

        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val site = editedSite
            if (site != null) {
                val result = siteRepository.updateSite(current.applyTo(site))
                _state.update { it.copy(isSaving = false) }
                when (result) {
                    is Result.Success -> _events.send(CreateSiteEvent.Saved)
                    is Result.Error -> snackbar.showError(result.error)
                }
            } else {
                val result = siteRepository.createSite(current.toNewSite(projectId))
                _state.update { it.copy(isSaving = false) }
                when (result) {
                    is Result.Success -> _events.send(CreateSiteEvent.Created(result.data))
                    is Result.Error -> snackbar.showError(result.error)
                }
            }
        }
    }

    private fun loadSite(id: String) {
        viewModelScope.launch {
            val site = siteRepository.getSiteById(id).first()
            if (site == null) {
                snackbar.showError(DataError.Local.NOT_FOUND)
                _events.send(CreateSiteEvent.Close)
                return@launch
            }
            editedSite = site
            _state.update { site.toFormState(it) }
        }
    }

    private fun prefillFromProject() {
        viewModelScope.launch {
            val project = projectRepository.getProjectById(projectId).first()
            _state.update { it.copy(locality = project?.locationName.orEmpty(), isLoading = false) }
        }
    }

    private fun addLocation() {
        if (_state.value.isLocating) return
        _state.update { it.copy(isLocating = true) }
        viewModelScope.launch {
            when (val result = locationProvider.getCurrentLocation()) {
                is Result.Success -> _state.update { it.copy(location = result.data, isLocating = false) }
                is Result.Error -> {
                    _state.update { it.copy(isLocating = false) }
                    snackbar.showError(result.error)
                }
            }
        }
    }
}