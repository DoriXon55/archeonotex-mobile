package com.app.archeonotex.presentation.ui.reminder.create

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.create_reminder_date_required
import archeonotex.shared.generated.resources.create_reminder_system_not_editable
import archeonotex.shared.generated.resources.create_reminder_title_required
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.Reminder
import com.app.archeonotex.domain.model.ReminderType
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.UiEvent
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

sealed interface CreateReminderEvent {
    data object Saved : CreateReminderEvent

    data object Close : CreateReminderEvent
}

class CreateReminderViewModel(
    savedStateHandle: SavedStateHandle,
    private val reminderRepository: ReminderRepository,
    private val snackbar: SnackbarController,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.CreateReminderScreen>()
    private val projectId = route.projectId

    private val editedReminderId = route.reminderId

    private var editedReminder: Reminder? = null

    private val _state = MutableStateFlow(
        CreateReminderState(
            isEditMode = editedReminderId != null,
            isLoading = editedReminderId != null,
        )
    )
    val state: StateFlow<CreateReminderState> = _state.asStateFlow()

    private val _events = Channel<CreateReminderEvent>(Channel.BUFFERED)
    val events: Flow<CreateReminderEvent> = _events.receiveAsFlow()

    init {
        editedReminderId?.let(::loadReminder)
    }

    fun onAction(action: CreateReminderAction) {
        when (action) {
            is CreateReminderAction.OnTitleChange ->
                _state.update { it.copy(title = action.value, titleError = null) }

            is CreateReminderAction.OnDescriptionChange ->
                _state.update { it.copy(description = action.value) }

            is CreateReminderAction.OnRemindAtChange ->
                _state.update { it.copy(remindAt = action.value, remindAtError = null) }

            CreateReminderAction.OnSaveClick -> save()
            CreateReminderAction.OnDeleteConfirm -> delete()
        }
    }

    private fun save() {
        val current = _state.value
        if (current.isSaving || current.isLoading) return

        val titleError = Res.string.create_reminder_title_required.takeIf { current.title.isBlank() }
        val remindAtError = Res.string.create_reminder_date_required.takeIf { current.remindAt == null }
        if (titleError != null || remindAtError != null) {
            _state.update { it.copy(titleError = titleError, remindAtError = remindAtError) }
            return
        }

        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val edited = editedReminder
            val result = if (edited != null) {
                current.applyTo(edited)?.let { reminderRepository.updateReminder(it) }
            } else {
                current.toNewReminderOrNull(projectId)?.let { reminderRepository.createReminder(it) }
            }
            _state.update { it.copy(isSaving = false) }
            when (result) {
                is Result.Success -> _events.send(CreateReminderEvent.Saved)
                is Result.Error -> snackbar.showError(result.error)
                null -> _state.update { it.copy(remindAtError = Res.string.create_reminder_date_required) }
            }
        }
    }

    private fun delete() {
        val id = editedReminderId ?: return
        if (_state.value.isSaving) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = reminderRepository.deleteReminder(id)
            _state.update { it.copy(isSaving = false) }
            when (result) {
                is Result.Success -> _events.send(CreateReminderEvent.Saved)
                is Result.Error -> snackbar.showError(result.error)
            }
        }
    }

    private fun loadReminder(id: String) {
        viewModelScope.launch {
            val reminder = reminderRepository.getReminderById(id).first()
            when {
                reminder == null -> {
                    snackbar.showError(DataError.Local.NOT_FOUND)
                    _events.send(CreateReminderEvent.Close)
                }
                reminder.type != ReminderType.CUSTOM -> {
                    snackbar.send(UiEvent.ShowSnackbar(Res.string.create_reminder_system_not_editable))
                    _events.send(CreateReminderEvent.Close)
                }
                else -> {
                    editedReminder = reminder
                    _state.update { reminder.toFormState(it) }
                }
            }
        }
    }
}