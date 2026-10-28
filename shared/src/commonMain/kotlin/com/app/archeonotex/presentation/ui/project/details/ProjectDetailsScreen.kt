package com.app.archeonotex.presentation.ui.project.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_back
import archeonotex.shared.generated.resources.common_cancel
import archeonotex.shared.generated.resources.common_more_options
import archeonotex.shared.generated.resources.project_details_delete_confirm
import archeonotex.shared.generated.resources.project_details_delete_message
import archeonotex.shared.generated.resources.project_details_delete_title
import archeonotex.shared.generated.resources.project_details_fab_add_artifact
import archeonotex.shared.generated.resources.project_details_fab_add_note
import archeonotex.shared.generated.resources.project_details_fab_add_reminder
import archeonotex.shared.generated.resources.project_details_menu_delete
import archeonotex.shared.generated.resources.project_details_menu_edit
import archeonotex.shared.generated.resources.project_details_tab_artifacts
import archeonotex.shared.generated.resources.project_details_tab_notes
import archeonotex.shared.generated.resources.project_details_tab_overview
import archeonotex.shared.generated.resources.project_details_tab_reports
import archeonotex.shared.generated.resources.report_generate
import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.ReminderType
import com.app.archeonotex.domain.model.SyncStatus
import com.app.archeonotex.presentation.components.artifacts.ArtifactTab
import com.app.archeonotex.presentation.components.notes.NoteTab
import com.app.archeonotex.presentation.components.OverviewTab
import com.app.archeonotex.presentation.components.projects.ProjectDetailsCard
import com.app.archeonotex.presentation.components.reports.ReportTab
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ArtifactUiItem
import com.app.archeonotex.presentation.ui.items.NoteUiItem
import com.app.archeonotex.presentation.ui.items.ReminderUiItem
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.uuid.Uuid

@Composable
@Preview
fun PreviewProjectDetailsScreen(){
    val fakeUserId = Uuid.random()
    val fakeProjectId = Uuid.random()
    val now = Clock.System.now()
    val fakeDate = LocalDate(2026, 9, 30)
    AppTheme {
        ProjectDetailsScreen(
            state = ProjectDetailsState(
                isLoading = false,
                project = Project(
                    id = fakeProjectId,
                    userId = fakeUserId,
                    name = "Wykopaliska Biskupin - Sektor 3",
                    description = "Zmockowany projekt do testów interfejsu",
                    azpNumber = "AZP-123",
                    permitNumber = "PERMIT-456",
                    permitIssuedAt = null,
                    permitExpiresAt = null,
                    reportDeadlineAt = null,
                    latitude = 52.787,
                    longitude = 17.738,
                    createdAt = now,
                    locationName = "Biskipin",
                    updatedAt = now,
                    version = 1,
                    isArchived = false,
                    syncStatus = SyncStatus.PENDING,
                    deletedAt = null
                ),
                artifacts = listOf(
                    ArtifactUiItem(
                        id = Uuid.random(),
                        name = "Artefakt",
                        context = "Znaleziony w ziemi",
                        artifactNumber = "321-wsk",
                        formattedDate = "15 OCTOBER 2026"
                    )
                ),
                notes = listOf(
                    NoteUiItem(
                        id = Uuid.random(),
                        title = "Notatka z dnia 15.10.2026",
                        formattedDate = "15 OCTOBER 2026"
                    )
                ),
                reminders = listOf(
                    ReminderUiItem(
                        id = Uuid.random(),
                        title = "Sprawozdanie",
                        type = ReminderType.CUSTOM
                    )
                )
            ),
            onAction = { },
            onEditProject = { },
            onArtifactClick = { },
            onNoteClick = { },
            onAddArtifact = { },
            onAddNote = { },
            onAddReminder = { },
            onEditReminder = { },
            onReportClick = { },
            onNavigateBack = {}
        )
    }
}


private enum class ProjectTab(val title: StringResource) {
    OVERVIEW(Res.string.project_details_tab_overview),
    ARTIFACTS(Res.string.project_details_tab_artifacts),
    NOTES(Res.string.project_details_tab_notes),
    REPORTS(Res.string.project_details_tab_reports)
}

@Composable
fun ProjectDetailsScreen(
    state: ProjectDetailsState,
    onAction: (ProjectDetailsAction) -> Unit,
    onEditProject: () -> Unit,
    onArtifactClick: (String) -> Unit,
    onNoteClick: (String) -> Unit,
    onAddArtifact: () -> Unit,
    onAddNote: () -> Unit,
    onAddReminder: () -> Unit,
    onEditReminder: (String) -> Unit,
    onReportClick: (String) -> Unit,
    onNavigateBack: () -> Unit
){


    var selectedTab by rememberSaveable { mutableStateOf(ProjectTab.OVERVIEW) }
    var expanded by remember { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }


    val editReminder: (String) -> Unit = {reminderId ->
        val type = state.reminders.firstOrNull {
            it.id.toString() == reminderId
        }?.type
        if (type == null || type == ReminderType.CUSTOM) onEditReminder(reminderId)
        else onEditProject()
    }


    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            when(selectedTab){
                ProjectTab.OVERVIEW -> AddFab(
                    description = stringResource(Res.string.project_details_fab_add_reminder),
                    onClick = onAddReminder
                )
                ProjectTab.ARTIFACTS -> AddFab(
                    description = stringResource(Res.string.project_details_fab_add_artifact),
                    onClick = onAddArtifact
                )
                ProjectTab.NOTES -> AddFab(
                    description = stringResource(Res.string.project_details_fab_add_note),
                    onClick = onAddNote
                )
                ProjectTab.REPORTS -> GenerateReportFab(
                    description = stringResource(Res.string.report_generate),
                    isGenerating = state.isGeneratingReport,
                    onClick = { onAction(ProjectDetailsAction.OnGenerateReportClick) }
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {  },
                colors = topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack){
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { expanded = !expanded }){
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = stringResource(Res.string.common_more_options),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {expanded = false}
                    ) {
                        DropdownMenuItem(
                            text = {Text(stringResource(Res.string.project_details_menu_edit))},
                            leadingIcon = {Icon(Icons.Outlined.Edit, contentDescription = null)},
                            onClick = {
                                expanded = false
                                onEditProject()
                            }
                        )

                        DropdownMenuItem(
                            text = {Text(stringResource(Res.string.project_details_menu_delete))},
                            leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                            onClick = {
                                expanded = false
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize()
        ) {
            ProjectDetailsCard(
                title = state.project?.name ?: "",
                latitude = state.project?.latitude,
                longitude = state.project?.longitude,
                modifier = Modifier.padding(horizontal = AppTheme.spacing.screenHorizontal)
                    .padding(bottom = AppTheme.spacing.medium),
            )

            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onSurface,
                edgePadding = 0.dp
            ){
                ProjectTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text(text = stringResource(tab.title)) }
                    )
                }
            }

            when(selectedTab)
            {
                ProjectTab.OVERVIEW -> OverviewTab(
                    state = state,
                    onEditReminder = onEditReminder,
                    onReminderDismiss = {onAction(ProjectDetailsAction.OnReminderDismiss(it))},
                    modifier = Modifier.weight(1f)
                )
                ProjectTab.ARTIFACTS -> ArtifactTab(
                    artifacts = state.artifacts,
                    onArtifactClick = onArtifactClick,
                    modifier = Modifier.weight(1f)
                )
                ProjectTab.NOTES -> NoteTab(
                    notes = state.notes,
                    onNoteClick = onNoteClick,
                    modifier = Modifier.weight(1f)
                )
                ProjectTab.REPORTS -> ReportTab(
                    reports = state.reports,
                    onReportClick = onReportClick,
                    modifier = Modifier.weight(1f)
                )
            }


        }





    }


    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.project_details_delete_title)) },
            text = { Text(stringResource(Res.string.project_details_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onAction(ProjectDetailsAction.OnDeleteConfirm)
                }) {
                    Text(
                        text = stringResource(Res.string.project_details_delete_confirm),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(Res.string.common_cancel))
                }
            },
        )
    }
}
@Composable
private fun AddFab(description: String, onClick: () -> Unit) {
    FloatingActionButton(onClick = onClick) {
        Icon(Icons.Default.Add, contentDescription = description)
    }
}

@Composable
private fun GenerateReportFab(description: String, isGenerating: Boolean, onClick: () -> Unit) {
    if (isGenerating) {
        FloatingActionButton(onClick = {}) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        }
    } else {
        AddFab(description = description, onClick = onClick)
    }
}