package com.app.archeonotex.presentation.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.onError
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import com.app.archeonotex.presentation.ui.items.toUiItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    projectRepository: ProjectRepository,
    userRepository: UserRepository,
    private val reminderRepository: ReminderRepository,
    private val snackbar: SnackbarController
) : ViewModel() {

    val state: StateFlow<DashboardState> = combine(
        userRepository.getActiveUser(),
        projectRepository.getRecentProjects(),
        reminderRepository.getActiveReminders()
    ) { user, projects, reminders ->
        DashboardState(
            username = user.fullName,
            isLoading = false,
            recentProjects = projects.map { it.toUiItem() },
            activeReminders = reminders.map { it.toUiItem() }
        )
    }.catch {
        snackbar.showError(DataError.Local.UNKNOWN)
        emit(DashboardState(isLoading = false))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardState(isLoading = true)
    )

    fun onAction(action: DashboardAction) {
        when (action) {
            is DashboardAction.OnDismissReminderClick -> dismissReminder(action.reminderId)
            DashboardAction.OnSyncClick -> {
                // TODO: wywołanie SyncRepository, gdy powstanie
            }
        }
    }

    private fun dismissReminder(reminderId: String) {
        viewModelScope.launch {
            reminderRepository.dismissReminder(reminderId).onError { snackbar.showError(it) }
        }
    }
}