package com.app.archeonotex.presentation.ui.report

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.report_error_file_missing
import archeonotex.shared.generated.resources.report_error_no_app
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.ReportStatus
import com.app.archeonotex.domain.report.FileOpenResult
import com.app.archeonotex.domain.report.ReportFileOpener
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.domain.repository.report.ReportRepository
import com.app.archeonotex.domain.repository.site.SiteRepository
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.UiEvent
import com.app.archeonotex.presentation.components.showError
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ReportEvent {
    data object Deleted : ReportEvent
}

private data class ProjectCounts(
    val sites: Int = 0,
    val notes: Int = 0,
    val artifacts: Int = 0,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModel(
    savedStateHandle: SavedStateHandle,
    private val reportRepository: ReportRepository,
    siteRepository: SiteRepository,
    noteRepository: NoteRepository,
    artifactRepository: ArtifactRepository,
    private val fileOpener: ReportFileOpener,
    private val snackbar: SnackbarController,
) : ViewModel() {

    private val reportId = savedStateHandle.toRoute<Route.ReportScreen>().reportId

    private val isDeleting = MutableStateFlow(false)

    private val reportFlow = reportRepository.getReportById(reportId)
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    private val counts: Flow<ProjectCounts> = reportFlow
        .map { it?.projectId?.toString() }
        .distinctUntilChanged()
        .flatMapLatest { projectId ->
            if (projectId == null) {
                flowOf(ProjectCounts())
            } else {
                combine(
                    siteRepository.getSitesForProject(projectId),
                    noteRepository.getNotesForProject(projectId),
                    artifactRepository.getArtifactsForProject(projectId),
                ) { sites, notes, artifacts ->
                    ProjectCounts(sites = sites.size, notes = notes.size, artifacts = artifacts.size)
                }
            }
        }

    val state: StateFlow<ReportState> = combine(reportFlow, counts, isDeleting) { report, counts, deleting ->
        ReportState(
            isLoading = false,
            report = report,
            isDeleting = deleting,
            siteCount = counts.sites,
            noteCount = counts.notes,
            artifactCount = counts.artifacts,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReportState(isLoading = true),
    )

    private val _events = Channel<ReportEvent>(Channel.BUFFERED)
    val events: Flow<ReportEvent> = _events.receiveAsFlow()

    fun onAction(action: ReportAction) {
        when (action) {
            ReportAction.OnOpenClick -> withFile { path, _ -> fileOpener.open(path) }
            ReportAction.OnShareClick -> withFile { path, title -> fileOpener.share(path, title) }
            ReportAction.OnDeleteConfirm -> delete()
        }
    }

    private fun withFile(action: (path: String, title: String) -> FileOpenResult) {
        val report = state.value.report ?: return
        val path = report.localPath
        if (report.status != ReportStatus.GENERATED || path == null) return
        val message = when (action(path, report.title)) {
            FileOpenResult.OPENED -> return
            FileOpenResult.NO_APP -> Res.string.report_error_no_app
            FileOpenResult.FILE_MISSING -> Res.string.report_error_file_missing
        }
        viewModelScope.launch { snackbar.send(UiEvent.ShowSnackbar(message, isError = true)) }
    }

    private fun delete() {
        if (isDeleting.value) return
        isDeleting.update { true }
        viewModelScope.launch {
            when (val result = reportRepository.deleteReport(reportId)) {
                is Result.Success -> _events.send(ReportEvent.Deleted)
                is Result.Error -> {
                    isDeleting.update { false }
                    snackbar.showError(result.error)
                }
            }
        }
    }
}