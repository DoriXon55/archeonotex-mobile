package com.app.archeonotex.presentation.ui.project.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.create_project_expires_before_issued
import archeonotex.shared.generated.resources.create_project_name_required
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.error.onError
import com.app.archeonotex.domain.model.dtos.project.hasExpiryBeforeIssue
import com.app.archeonotex.domain.model.dtos.project.toNewProject
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


sealed interface CreateProjectEvent {
    data object Saved : CreateProjectEvent
}

class CreateProjectViewModel(
    private val projectRepository: ProjectRepository,
    private val snackbar: SnackbarController
) : ViewModel() {
    private val _state = MutableStateFlow(CreateProjectState())
    val state: StateFlow<CreateProjectState> = _state.asStateFlow()

    private val _events = Channel<CreateProjectEvent>(Channel.BUFFERED)
    val events: Flow<CreateProjectEvent> = _events.receiveAsFlow()

    fun onAction(action: CreateProjectAction) {
        when (action) {
            is CreateProjectAction.OnNameChange ->
                _state.update { it.copy(name = action.value, nameError = null) }

            is CreateProjectAction.OnLocationChange ->
                _state.update { it.copy(locationName = action.value) }

            is CreateProjectAction.OnAzpNumberChange ->
                _state.update { it.copy(azpNumber = action.value) }

            is CreateProjectAction.OnPermitNumberChange ->
                _state.update { it.copy(permitNumber = action.value) }

            is CreateProjectAction.OnDescriptionChange ->
                _state.update { it.copy(description = action.value) }

            is CreateProjectAction.OnPermitIssuedChange ->
                _state.update { it.copy(permitIssuedAt = action.value, permitExpiresError = null) }

            is CreateProjectAction.OnPermitExpiresChange ->
                _state.update { it.copy(permitExpiresAt = action.value, permitExpiresError = null) }

            is CreateProjectAction.OnReportDeadlineChange ->
                _state.update { it.copy(reportDeadlineAt = action.value) }

            CreateProjectAction.OnSaveClick -> save()
        }
    }


    private fun save() {
        val current = _state.value
        if (current.isSaving) return

        val nameError = Res.string.create_project_name_required
            .takeIf { current.name.isBlank() }
        val expiresError = Res.string.create_project_expires_before_issued
            .takeIf { current.hasExpiryBeforeIssue() }

        if (nameError != null || expiresError != null) {
            _state.update { it.copy(nameError = nameError, permitExpiresError = expiresError) }
            return
        }

        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = projectRepository.createProject(current.toNewProject())
            _state.update { it.copy(isSaving = false) }
            result.onError { error -> snackbar.showError(error) }
            if (result is Result.Success) {
                _events.send(CreateProjectEvent.Saved)
            }
        }
    }
}




