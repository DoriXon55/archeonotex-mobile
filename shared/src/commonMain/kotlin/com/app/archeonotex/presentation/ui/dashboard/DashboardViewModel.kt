package com.app.archeonotex.presentation.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.onError
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.site.SiteRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import com.app.archeonotex.presentation.ui.items.toUiItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    projectRepository: ProjectRepository,
    siteRepository: SiteRepository,
    preferences: AppPreferences,
    userRepository: UserRepository,
    private val reminderRepository: ReminderRepository,
    private val snackbar: SnackbarController
) : ViewModel() {

    private val continueSite: Flow<ContinueSiteUiItem?> = preferences.lastSiteIdFlow.flatMapLatest { siteId ->
        if (siteId == null) flowOf(null)
        else siteRepository.getSiteById(siteId).flatMapLatest { site ->
            if (site == null) flowOf(null)
            else projectRepository.getProjectById(site.projectId.toString()).map { project ->
                project?.let { ContinueSiteUiItem(siteId = siteId, siteLabel = site.label, projectName = it.name) }
            }
        }
    }

    val state: StateFlow<DashboardState> = combine(
        userRepository.getActiveUser(),
        continueSite,
        projectRepository.getRecentProjects(),
        reminderRepository.getActiveReminders()
    ) { user, continueSite, projects, reminders ->
        DashboardState(
            username = user.fullName,
            isLoading = false,
            continueSite = continueSite,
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
        }
    }

    private fun dismissReminder(reminderId: String) {
        viewModelScope.launch {
            reminderRepository.dismissReminder(reminderId).onError { snackbar.showError(it) }
        }
    }
}