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
import com.app.archeonotex.domain.repository.note.NoteRepository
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
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime


sealed interface CreateNoteEvent{
    data object Saved : CreateNoteEvent

    // Edytowanej notatki nie ma w bazie (np. została usunięta) - zamykamy formularz.
    data object Close : CreateNoteEvent
}


class CreateNoteViewModel(
    savedStateHandle: SavedStateHandle,
    private val locationProvider: LocationProvider,
    private val noteRepository: NoteRepository,
    private val snackbar: SnackbarController,
    private val speechToText: SpeechToText
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.CreateNoteScreen>()
    private val projectId = route.projectId

    private val editedNoteId = route.noteId

    private var editedNote: Note? = null

    private val _state = MutableStateFlow(CreateNoteState(
        isSpeechAvailable = speechToText.isAvailable(),
        isEditMode = editedNoteId != null,
        isLoading = editedNoteId != null,
    ))
    val state: StateFlow<CreateNoteState> = _state.asStateFlow()

    private val _events = Channel<CreateNoteEvent>(Channel.BUFFERED)
    val events: Flow<CreateNoteEvent> = _events.receiveAsFlow()


    private var listenJob: Job? = null
    private var contentBeforeDictation = ""

    init {
        editedNoteId?.let(::loadNote)
    }


    fun onAction(action: CreateNoteAction)
    {
        when(action)
        {
            is CreateNoteAction.OnContentChange -> _state.update {
                stopDictation()
                it.copy(content = action.value) }

            CreateNoteAction.OnSaveClick -> save()
            is CreateNoteAction.OnTitleChange -> _state.update { it.copy(title = action.value, titleError = null) }
            CreateNoteAction.OnAddLocationClick -> addLocation()
            is CreateNoteAction.OnRecordedDateChange -> _state.update {
                val tz = TimeZone.currentSystemDefault()
                val time = it.recordedAt.toLocalDateTime(tz).time
                it.copy(recordedAt = LocalDateTime(action.date, time).toInstant(tz))
            }
            CreateNoteAction.OnRemoveLocationClick -> _state.update { it.copy(location = null) }
            CreateNoteAction.OnMicClick -> toggleDictation()
        }
    }


    private fun save() {
        stopDictation()
        val current = _state.value
        if (current.isSaving || current.isLoading) return

        val titleError = Res.string.create_note_title_required
            .takeIf { current.title.isBlank() }

        if (titleError != null) {
            _state.update { it.copy(titleError = titleError) }
            return
        }


        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val note = editedNote
            val result = if (note != null) {
                noteRepository.updateNote(current.applyTo(note))
            } else {
                noteRepository.createNote(current.toNewNote(projectId))
            }
            _state.update { it.copy(isSaving = false) }
            when (result) {
                is Result.Success -> _events.send(CreateNoteEvent.Saved)
                is Result.Error -> snackbar.showError(result.error)
            }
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
        }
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