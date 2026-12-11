package com.app.archeonotex.presentation.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.onError
import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.Site
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.domain.repository.site.SiteRepository
import com.app.archeonotex.domain.repository.sync.SyncRepository
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import com.app.archeonotex.presentation.ui.items.toUiItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

private data class SiteRef(
    val siteId: String,
    val siteLabel: String,
    val projectId: String,
    val projectName: String,
)

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    projectRepository: ProjectRepository,
    siteRepository: SiteRepository,
    noteRepository: NoteRepository,
    artifactRepository: ArtifactRepository,
    syncRepository: SyncRepository,
    preferences: AppPreferences,
    userRepository: UserRepository,
    private val reminderRepository: ReminderRepository,
    private val snackbar: SnackbarController
) : ViewModel() {

    private val recentProjects: Flow<List<Project>> = projectRepository.getRecentProjects()
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    private val lastOpenedSite: Flow<SiteRef?> = preferences.lastSiteIdFlow.flatMapLatest { siteId ->
        if (siteId == null) flowOf(null)
        else siteRepository.getSiteById(siteId).flatMapLatest { site ->
            if (site == null) flowOf(null)
            else projectRepository.getProjectById(site.projectId.toString()).map { project ->
                project?.let {
                    SiteRef(
                        siteId = siteId,
                        siteLabel = site.label,
                        projectId = site.projectId.toString(),
                        projectName = it.name
                    )
                }
            }
        }
    }

    private val newestSite: Flow<SiteRef?> = recentProjects.flatMapLatest { projects ->
        if (projects.isEmpty()) flowOf(null)
        else combine(
            projects.map { project ->
                siteRepository.getSitesForProject(project.id.toString()).map { sites -> project to sites }
            }
        ) { groups: Array<Pair<Project, List<Site>>> ->
            groups.firstOrNull { (_, sites) -> sites.isNotEmpty() }?.let { (project, sites) ->
                val site = sites.last()
                SiteRef(
                    siteId = site.id.toString(),
                    siteLabel = site.label,
                    projectId = project.id.toString(),
                    projectName = project.name
                )
            }
        }
    }

    private val continueSite: Flow<ContinueSiteUiItem?> =
        combine(lastOpenedSite, newestSite) { opened, newest -> opened ?: newest }
            .distinctUntilChanged()
            .flatMapLatest { ref ->
                if (ref == null) flowOf(null)
                else combine(
                    noteRepository.getNotesForProject(ref.projectId),
                    artifactRepository.getArtifactsForProject(ref.projectId)
                ) { notes, artifacts ->
                    val lastRecordedAt = (
                            notes.filter { it.siteId.toString() == ref.siteId }.map { it.recordedAt } +
                                    artifacts.filter { it.siteId.toString() == ref.siteId }.map { it.recordedAt }
                            ).maxOrNull()
                    ContinueSiteUiItem(
                        siteId = ref.siteId,
                        siteLabel = ref.siteLabel,
                        projectName = ref.projectName,
                        lastEntry = lastRecordedAt?.toDayText()
                    )
                }
            }

    private val pendingCount: Flow<Int> = syncRepository.overview
        .map { it.pendingCount }
        .distinctUntilChanged()

    val state: StateFlow<DashboardState> = combine(
        userRepository.getActiveUser(),
        continueSite,
        recentProjects,
        reminderRepository.getActiveReminders(),
        pendingCount
    ) { user, continueSite, projects, reminders, pendingCount ->
        DashboardState(
            username = user.fullName,
            isLoading = false,
            continueSite = continueSite,
            recentProjects = projects.map { it.toUiItem() },
            activeReminders = reminders.map { it.toUiItem() },
            pendingCount = pendingCount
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

private fun Instant.toDayText(timeZone: TimeZone = TimeZone.currentSystemDefault()): String =
    toLocalDateTime(timeZone).date.toString().split('-').let { (year, month, day) -> "$day.$month.$year" }