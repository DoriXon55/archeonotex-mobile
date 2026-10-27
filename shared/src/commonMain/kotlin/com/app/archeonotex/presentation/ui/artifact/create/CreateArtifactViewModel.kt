package com.app.archeonotex.presentation.ui.artifact.create

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.create_artifact_depth_invalid
import archeonotex.shared.generated.resources.create_artifact_name_required
import archeonotex.shared.generated.resources.create_artifact_number_required
import archeonotex.shared.generated.resources.create_artifact_weight_invalid
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.location.LocationProvider
import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.dtos.artifact.isInvalidDecimal
import com.app.archeonotex.domain.model.dtos.artifact.toNewArtifact
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.speech.SpeechEvent
import com.app.archeonotex.domain.speech.SpeechToText
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

sealed interface CreateArtifactEvent {
    data object Saved : CreateArtifactEvent

    // Edytowanego artefaktu nie ma w bazie (np. został usunięty) - zamykamy formularz.
    data object Close : CreateArtifactEvent
}

class CreateArtifactViewModel(
    savedStateHandle: SavedStateHandle,
    private val locationProvider: LocationProvider,
    private val artifactRepository: ArtifactRepository,
    private val snackbar: SnackbarController,
    private val speechToText: SpeechToText,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.CreateArtifactScreen>()
    private val projectId = route.projectId

    private val editedArtifactId = route.artifactId

    private var editedArtifact: Artifact? = null

    private val _state = MutableStateFlow(
        CreateArtifactState(
            isSpeechAvailable = speechToText.isAvailable(),
            isEditMode = editedArtifactId != null,
            isLoading = editedArtifactId != null,
        )
    )
    val state: StateFlow<CreateArtifactState> = _state.asStateFlow()

    private val _events = Channel<CreateArtifactEvent>(Channel.BUFFERED)
    val events: Flow<CreateArtifactEvent> = _events.receiveAsFlow()

    private var listenJob: Job? = null
    private var contextBeforeDictation = ""

    init {
        editedArtifactId?.let(::loadArtifact)
    }

    fun onAction(action: CreateArtifactAction) {
        when (action) {
            is CreateArtifactAction.OnNumberChange ->
                _state.update { it.copy(number = action.value, numberError = null) }

            is CreateArtifactAction.OnNameChange ->
                _state.update { it.copy(name = action.value, nameError = null) }

            is CreateArtifactAction.OnMaterialChange ->
                _state.update { it.copy(material = action.value) }

            is CreateArtifactAction.OnDimensionsChange ->
                _state.update { it.copy(dimensions = action.value) }

            is CreateArtifactAction.OnWeightChange ->
                _state.update { it.copy(weight = action.value, weightError = null) }

            is CreateArtifactAction.OnDepthChange ->
                _state.update { it.copy(depth = action.value, depthError = null) }

            is CreateArtifactAction.OnConditionChange ->
                _state.update { it.copy(condition = action.value) }

            is CreateArtifactAction.OnContextChange -> {
                stopDictation()
                _state.update { it.copy(context = action.value) }
            }

            CreateArtifactAction.OnMicClick -> toggleDictation()

            is CreateArtifactAction.OnRecordedDateChange -> updateRecordedDate(action.date)

            CreateArtifactAction.OnAddLocationClick -> addLocation()
            CreateArtifactAction.OnRemoveLocationClick -> _state.update { it.copy(location = null) }
            CreateArtifactAction.OnSaveClick -> save()
        }
    }

    private fun updateRecordedDate(date: LocalDate) {
        _state.update {
            val tz = TimeZone.currentSystemDefault()
            val time = it.recordedAt.toLocalDateTime(tz).time
            it.copy(recordedAt = LocalDateTime(date, time).toInstant(tz))
        }
    }

    private fun save() {
        stopDictation()
        val current = _state.value
        if (current.isSaving || current.isLoading) return

        val numberError = Res.string.create_artifact_number_required
            .takeIf { current.number.isBlank() }
        val nameError = Res.string.create_artifact_name_required
            .takeIf { current.name.isBlank() }
        val weightError = Res.string.create_artifact_weight_invalid
            .takeIf { current.weight.isInvalidDecimal() }
        val depthError = Res.string.create_artifact_depth_invalid
            .takeIf { current.depth.isInvalidDecimal() }

        if (listOf(numberError, nameError, weightError, depthError).any { it != null }) {
            _state.update {
                it.copy(
                    numberError = numberError,
                    nameError = nameError,
                    weightError = weightError,
                    depthError = depthError,
                )
            }
            return
        }

        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val artifact = editedArtifact
            val result = if (artifact != null) {
                artifactRepository.updateArtifact(current.applyTo(artifact))
            } else {
                artifactRepository.createArtifact(current.toNewArtifact(projectId))
            }
            _state.update { it.copy(isSaving = false) }
            when (result) {
                is Result.Success -> _events.send(CreateArtifactEvent.Saved)
                is Result.Error -> snackbar.showError(result.error)
            }
        }
    }

    private fun loadArtifact(id: String) {
        viewModelScope.launch {
            val artifact = artifactRepository.getArtifactById(id).first()
            if (artifact == null) {
                snackbar.showError(DataError.Local.NOT_FOUND)
                _events.send(CreateArtifactEvent.Close)
                return@launch
            }
            editedArtifact = artifact
            _state.update { artifact.toFormState(it) }
        }
    }

    private fun toggleDictation() {
        if (listenJob?.isCompleted == false) {
            stopDictation()
            return
        }
        contextBeforeDictation = _state.value.context
        _state.update { it.copy(isListening = true) }

        listenJob = viewModelScope.launch {
            try {
                speechToText.listen().collect { event ->
                    when (event) {
                        SpeechEvent.Listening -> Unit
                        is SpeechEvent.Failed -> snackbar.showError(event.error)
                        is SpeechEvent.Partial -> showDictated(event.text)
                        is SpeechEvent.Final -> showDictated(event.text)
                    }
                }
            } finally {
                _state.update { it.copy(isListening = false) }
            }
        }
    }

    private fun showDictated(text: String) {
        _state.update {
            it.copy(
                context = if (contextBeforeDictation.isBlank()) text
                else contextBeforeDictation.trimEnd() + " " + text
            )
        }
    }

    private fun stopDictation() {
        listenJob?.cancel()
    }

    private fun addLocation() {
        if (_state.value.isLocating) return
        _state.update { it.copy(isLocating = true) }
        viewModelScope.launch {
            when (val result = locationProvider.getCurrentLocation()) {
                is Result.Success -> _state.update {
                    it.copy(location = result.data, isLocating = false)
                }

                is Result.Error -> {
                    _state.update { it.copy(isLocating = false) }
                    snackbar.showError(result.error)
                }
            }
        }
    }
}