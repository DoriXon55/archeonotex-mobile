package com.app.archeonotex.presentation.ui.dashboard.model

import com.app.archeonotex.presentation.ui.dashboard.DashboardState
import kotlin.uuid.Uuid

object DashboardPreviewData {
    val fakeProjects = listOf(
        ProjectUiItem(
            id = Uuid.random(),
            title = "Biskupin Sektor C",
            location = "Wielkopolska",
            formattedDate = "Dzisiaj, 09:00"
        ),
        ProjectUiItem(
            id = Uuid.random(),
            title = "Cmentarzysko Wenedów",
            location = "Kujawy",
            formattedDate = "Wczoraj, 14:30"
        ),
        ProjectUiItem(
            id = Uuid.random(),
            title = "Zamek w Malborku - Piwnice",
            location = "Pomorze",
            formattedDate = "10.09.2026"
        )
    )

    val fakeReminders = listOf(
        ReminderUiItem(
            id = Uuid.random(),
            title = "Uzupełnij dziennik polowy",
            type = "Raport"
        ),
        ReminderUiItem(
            id = Uuid.random(),
            title = "Zrób synchronizację offline",
            type = "System"
        ),
        ReminderUiItem(
            id = Uuid.random(),
            title = "Wygasa pozwolenie na wykopaliska (AZP)",
            type = "Dokumenty"
        )
    )

    val successState = DashboardState(
        username = "Jan",
        recentProjects = fakeProjects,
        isLoading = false,
        errorMessage = null
    )
    val loadingState = DashboardState(isLoading = true)
}