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
import archeonotex.shared.generated.resources.error_duplicate
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.location.LocationProvider
import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.dtos.artifact.isInvalidDecimal
import com.app.archeonotex.domain.model.dtos.artifact.toNewArtifact
import com.app.archeonotex.domain.photo.PhotoError
import com.app.archeonotex.domain.photo.PhotoStorage
import com.app.archeonotex.domain.photo.PhotoSyncRepository
import com.app.archeonotex.domain.photo.PickedPhoto
import com.app.archeonotex.domain.repository.artifact.ArtifactPhotoRepository
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.site.SiteRepository
import com.app.archeonotex.domain.speech.SpeechEvent
import com.app.archeonotex.domain.speech.SpeechToText
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.UiEvent
import com.app.archeonotex.presentation.components.photos.toUiText
import com.app.archeonotex.presentation.components.showError
import com.app.archeonotex.presentation.ui.items.toPhotoRef
import com.app.archeonotex.presentation.ui.items.toOption
import com.app.archeonotex.presentation.ui.items.toPhotoUiItem
import com.app.archeonotex.presentation.util.PhotoFormDrafts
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

    data object Close : CreateArtifactEvent
}

class CreateArtifactViewModel(
    savedStateHandle: SavedStateHandle,
    private val locationProvider: LocationProvider,
    private val artifactRepository: ArtifactRepository,
    private val siteRepository: SiteRepository,
    private val snackbar: SnackbarController,
    private val speechToText: SpeechToText,
    private val artifactPhotoRepository: ArtifactPhotoRepository,
    private val photoStorage: PhotoStorage,
    private val photoSync: PhotoSyncRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.CreateArtifactScreen>()

    private val editedArtifactId = route.artifactId

    private var editedArtifact: Artifact? = null

    private val _state = MutableStateFlow(
        CreateArtifactState(
            siteId = route.siteId,
            isSpeechAvailable = speechToText.isAvailable(),
            isEditMode = editedArtifactId != null,
            isLoading = editedArtifactId != null,
        )
    )
    val state: StateFlow<CreateArtifactState> = _state.asStateFlow()

    private val _events = Channel<CreateArtifactEvent>(Channel.BUFFERED)
    val events: Flow<CreateArtifactEvent> = _events.receiveAsFlow()

    private val photoDrafts = PhotoFormDrafts(photoStorage)

    private var listenJob: Job? = null
    private var contextBeforeDictation = ""

    init {
        editedArtifactId?.let(::loadArtifact)
        loadSites(route.siteId)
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
            is CreateArtifactAction.OnSiteSelect -> _state.update { it.copy(siteId = action.siteId) }

            CreateArtifactAction.OnTakePhotoClick, CreateArtifactAction.OnPickPhotosClick -> Unit
            is CreateArtifactAction.OnPhotosPicked -> importPhotos(action.photos)
            is CreateArtifactAction.OnPhotoPickFailed -> showPhotoError(action.error)
            is CreateArtifactAction.OnRemovePhotoClick -> removePhoto(action.photoId)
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
        if (current.isSaving || current.isLoading || current.isAddingPhoto) return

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
            val photoChanges = photoDrafts.changes()
            val result = if (artifact != null) {
                artifactRepository.updateArtifact(current.applyTo(artifact), photoChanges)
            } else {
                artifactRepository.createArtifact(current.toNewArtifact(current.siteId), photoChanges.added)
            }
            _state.update { it.copy(isSaving = false) }
            when (result) {
                is Result.Success -> {
                    photoDrafts.onSaved()
                    _events.send(CreateArtifactEvent.Saved)
                }
                is Result.Error -> if (result.error == DataError.Local.DUPLICATE) {
                    _state.update { it.copy(numberError = Res.string.error_duplicate) }
                } else {
                    snackbar.showError(result.error)
                }
            }
        }
    }

    private fun loadSites(siteId: String) {
        viewModelScope.launch {
            val site = siteRepository.getSiteById(siteId).first() ?: return@launch
            val options = siteRepository.getSitesForProject(site.projectId.toString()).first().map { it.toOption() }
            _state.update { it.copy(sites = options) }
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
            loadPhotos(id)
        }
    }

    private suspend fun loadPhotos(artifactId: String) {
        val photos = artifactPhotoRepository.getPhotosForArtifact(artifactId).first()
        _state.update { state -> state.copy(photos = photos.map { it.toPhotoUiItem() } + state.photos) }
        photos.filter { it.driveFileId != null }.forEach { photo ->
            viewModelScope.launch {
                val path = photoSync.ensureLocal(photo.toPhotoRef()) ?: return@launch
                if (path == photo.localPath) return@launch
                _state.update { state ->
                    state.copy(photos = state.photos.map { if (it.id == photo.id.toString()) it.copy(localPath = path) else it })
                }
            }
        }
    }

    private fun importPhotos(picked: List<PickedPhoto>) {
        if (picked.isEmpty()) return
        _state.update { it.copy(addingPhotos = it.addingPhotos + picked.size) }
        viewModelScope.launch {
            for (photo in picked) {
                when (val result = photoStorage.import(photo)) {
                    is Result.Success -> {
                        photoDrafts.add(result.data)
                        _state.update {
                            it.copy(photos = it.photos + result.data.toPhotoUiItem(), addingPhotos = it.addingPhotos - 1)
                        }
                    }
                    is Result.Error -> {
                        _state.update { it.copy(addingPhotos = it.addingPhotos - 1) }
                        showPhotoError(result.error)
                    }
                }
            }
        }
    }

    private fun removePhoto(photoId: String) {
        val photo = _state.value.photos.firstOrNull { it.id == photoId } ?: return
        photoDrafts.remove(photo)
        _state.update { state -> state.copy(photos = state.photos.filterNot { it.id == photoId }) }
    }

    private fun showPhotoError(error: PhotoError) {
        viewModelScope.launch { snackbar.send(UiEvent.ShowSnackbar(error.toUiText(), isError = true)) }
    }

    override fun onCleared() {
        photoDrafts.onDiscarded()
        super.onCleared()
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