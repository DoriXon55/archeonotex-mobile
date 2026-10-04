package com.app.archeonotex.presentation.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.archeonotex.domain.error.onError
import com.app.archeonotex.domain.error.toUiText
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.presentation.components.UiEvent
import com.app.archeonotex.presentation.ui.items.toUiItem
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val projectRepository: ProjectRepository,
    private val userRepository: UserRepository,
    private val reminderRepository: ReminderRepository
): ViewModel(){

    private val eventChannel = Channel<UiEvent>()
    val uiEvent = eventChannel.receiveAsFlow()


   val state: StateFlow<DashboardState> = combine(
       userRepository.getActiveUser(),
       projectRepository.getRecentProjects(),
       reminderRepository.getActiveReminders()
   ){ user, projects, reminders ->
       DashboardState(
           username = user.fullName,
           isLoading = false,
           recentProjects = projects.map { it.toUiItem() },
           activeReminders = reminders.map { it.toUiItem() }
       )
   }.stateIn(
       scope = viewModelScope,
       started = SharingStarted.WhileSubscribed(5000),
       initialValue = DashboardState(isLoading = true)
   )

    fun onAction(action: DashboardAction)
    {
        when(action)
        {
            is DashboardAction.OnDismissReminderClick -> {
                viewModelScope.launch {
                    val result = reminderRepository.dismissReminder(action.reminderId, action.userId)
                    result.onError {
                        error -> eventChannel.send(UiEvent.ShowSnackbar(error.toUiText(), isError = true))
                    }

                }
            }
            DashboardAction.OnSyncClick -> {}
            else -> {}

        }
    }

}