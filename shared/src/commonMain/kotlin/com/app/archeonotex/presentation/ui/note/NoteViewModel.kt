package com.app.archeonotex.presentation.ui.note

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface NoteEvent {
    // Notatka usunięta -> wracamy do projektu.
    data object Deleted : NoteEvent
}

class NoteViewModel(
    savedStateHandle: SavedStateHandle,
    private val noteRepository: NoteRepository,
    private val snackbar: SnackbarController,
) : ViewModel() {

    private val noteId = savedStateHandle.toRoute<Route.NoteScreen>().noteId

    private val isDeleting = MutableStateFlow(false)

    val state: StateFlow<NoteState> = combine(noteRepository.getNoteById(noteId), isDeleting) { note, deleting ->
        NoteState(isLoading = false, note = note, isDeleting = deleting)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NoteState(isLoading = true),
    )

    private val _events = Channel<NoteEvent>(Channel.BUFFERED)
    val events: Flow<NoteEvent> = _events.receiveAsFlow()

    fun onAction(action: NoteAction) {
        when (action) {
            NoteAction.OnDeleteConfirm -> delete()
        }
    }

    private fun delete() {
        if (isDeleting.value) return
        isDeleting.update { true }
        viewModelScope.launch {
            when (val result = noteRepository.deleteNote(noteId)) {
                is Result.Success -> _events.send(NoteEvent.Deleted)
                is Result.Error -> {
                    isDeleting.update { false }
                    snackbar.showError(result.error)
                }
            }
        }
    }
}