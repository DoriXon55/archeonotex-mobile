package com.app.archeonotex.presentation.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.Reminder
import com.app.archeonotex.domain.repository.ProjectRepository
import com.app.archeonotex.presentation.ui.dashboard.model.ProjectUiItem
import com.app.archeonotex.presentation.ui.dashboard.model.ReminderUiItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class DashboardViewModel(
    private val projectRepository: ProjectRepository
): ViewModel(){
    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()


    init {
        loadInitialData()
    }

    fun onAction(action : DashboardAction)
    {
        when(action)
        {
            is DashboardAction.OnReminderClick -> {}
            is DashboardAction.OnSettingsClick -> {}
            is DashboardAction.OnProjectClick -> {}
            is DashboardAction.OnRefresh -> {}
            is DashboardAction.OnDismissReminder -> {}
        }
    }

    private fun loadInitialData(){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            delay(1500)
            val fakeProjects = listOf(
                ProjectUiItem(
                    id = Uuid.random(),
                    title = "Wykopaliska Biskupin - Sektor 3",
                    location = "Biskupin",
                    formattedDate = "Dzisiaj, 14:20"
                ),
                ProjectUiItem(
                    id = Uuid.random(),
                    title = "Cmentarzysko Wenedów",
                    location = "Wendy",
                    formattedDate = "Wczoraj, 09:15"
                )
            )

            val fakeReminders = listOf(
                ReminderUiItem(id = Uuid.random(), title = "Zrób synchronizację offline", type = "REPORT"),
                ReminderUiItem(id = Uuid.random(), title = "Uzupełnij dziennik polowy z wtorku", type = "DEALDINE")
            )

            _state.update {
                it.copy(
                    username = "Jan",
                    recentProjects = fakeProjects,
                    reminders = fakeReminders,
                    isLoading = false
                )
            }
        }
    }

}