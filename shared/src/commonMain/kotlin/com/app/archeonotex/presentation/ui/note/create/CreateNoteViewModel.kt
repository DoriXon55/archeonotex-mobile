package com.app.archeonotex.presentation.ui.note.create

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.create_note_title_required
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.location.LocationProvider
import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.domain.model.dtos.note.toNewNote
import com.app.archeonotex.domain.photo.PhotoError
import com.app.archeonotex.domain.photo.PhotoStorage
import com.app.archeonotex.domain.photo.PhotoSyncRepository
import com.app.archeonotex.domain.photo.PickedPhoto
import com.app.archeonotex.domain.repository.note.NotePhotoRepository
import com.app.archeonotex.domain.repository.note.NoteRepository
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
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime


sealed interface CreateNoteEvent{
    data object Saved : CreateNoteEvent

    data object Close : CreateNoteEvent
}


class CreateNoteViewModel(
    savedStateHandle: SavedStateHandle,
    private val locationProvider: LocationProvider,
    private val noteRepository: NoteRepository,
    private val siteRepository: SiteRepository,
    private val snackbar: SnackbarController,
    private val speechToText: SpeechToText,
    private val notePhotoRepository: NotePhotoRepository,
    private val photoStorage: PhotoStorage,
    private val photoSync: PhotoSyncRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.CreateNoteScreen>()

    private val editedNoteId = route.noteId

    private var editedNote: Note? = null

    private val _state = MutableStateFlow(CreateNoteState(
        siteId = route.siteId,
        isSpeechAvailable = speechToText.isAvailable(),
        isEditMode = editedNoteId != null,
        isLoading = editedNoteId != null,
    ))
    val state: StateFlow<CreateNoteState> = _state.asStateFlow()

    private val _events = Channel<CreateNoteEvent>(Channel.BUFFERED)
    val events: Flow<CreateNoteEvent> = _events.receiveAsFlow()


    private val photoDrafts = PhotoFormDrafts(photoStorage)

    private var listenJob: Job? = null
    private var contentBeforeDictation = ""

    init {
        editedNoteId?.let(::loadNote)
        loadSites(route.siteId)
    }


    fun onAction(action: CreateNoteAction)
    {
        when(action)
        {
            is CreateNoteAction.OnContentChange -> _state.update {
                stopDictation()
                it.copy(content = action.value) }

            CreateNoteAction.OnSaveClick -> save()
            is CreateNoteAction.OnSiteSelect -> _state.update { it.copy(siteId = action.siteId) }
            is CreateNoteAction.OnTitleChange -> _state.update { it.copy(title = action.value, titleError = null) }
            CreateNoteAction.OnAddLocationClick -> addLocation()
            is CreateNoteAction.OnRecordedDateChange -> _state.update {
                val tz = TimeZone.currentSystemDefault()
                val time = it.recordedAt.toLocalDateTime(tz).time
                it.copy(recordedAt = LocalDateTime(action.date, time).toInstant(tz))
            }
            CreateNoteAction.OnRemoveLocationClick -> _state.update { it.copy(location = null) }
            CreateNoteAction.OnMicClick -> toggleDictation()

            CreateNoteAction.OnTakePhotoClick, CreateNoteAction.OnPickPhotosClick -> Unit
            is CreateNoteAction.OnPhotosPicked -> importPhotos(action.photos)
            is CreateNoteAction.OnPhotoPickFailed -> showPhotoError(action.error)
            is CreateNoteAction.OnRemovePhotoClick -> removePhoto(action.photoId)
        }
    }


    private fun save() {
        stopDictation()
        val current = _state.value
        if (current.isSaving || current.isLoading || current.isAddingPhoto) return

        val titleError = Res.string.create_note_title_required
            .takeIf { current.title.isBlank() }

        if (titleError != null) {
            _state.update { it.copy(titleError = titleError) }
            return
        }


        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val note = editedNote
            val photoChanges = photoDrafts.changes()
            val result = if (note != null) {
                noteRepository.updateNote(current.applyTo(note), photoChanges)
            } else {
                noteRepository.createNote(current.toNewNote(current.siteId), photoChanges.added)
            }
            _state.update { it.copy(isSaving = false) }
            when (result) {
                is Result.Success -> {
                    photoDrafts.onSaved()
                    _events.send(CreateNoteEvent.Saved)
                }
                is Result.Error -> snackbar.showError(result.error)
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

    private fun loadNote(id: String) {
        viewModelScope.launch {
            val note = noteRepository.getNoteById(id).first()
            if (note == null) {
                snackbar.showError(DataError.Local.NOT_FOUND)
                _events.send(CreateNoteEvent.Close)
                return@launch
            }
            editedNote = note
            _state.update { note.toFormState(it) }
            loadPhotos(id)
        }
    }

    private suspend fun loadPhotos(noteId: String) {
        val photos = notePhotoRepository.getPhotosForNote(noteId).first()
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

    private fun addLocation(){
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
    private fun toggleDictation(){
        if (listenJob?.isCompleted == false){
            stopDictation()
            return
        }
        contentBeforeDictation = _state.value.content
        _state.update { it.copy(isListening = true) }

        listenJob = viewModelScope.launch {
            try {
                speechToText.listen().collect {
                        event ->
                    when(event){
                        SpeechEvent.Listening -> Unit
                        is SpeechEvent.Failed -> snackbar.showError(event.error)
                        is SpeechEvent.Final -> showDictated(event.text)
                        is SpeechEvent.Partial -> showDictated(event.text)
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
                content = if (contentBeforeDictation.isBlank()) text
                else contentBeforeDictation.trimEnd() + " " + text
            )
        }
    }

    private fun stopDictation() {
        listenJob?.cancel()
    }




}