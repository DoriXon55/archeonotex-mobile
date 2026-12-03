package com.app.archeonotex.presentation.ui.project.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Unarchive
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
import archeonotex.shared.generated.resources.project_details_fab_add_site
import archeonotex.shared.generated.resources.project_details_fab_add_reminder
import archeonotex.shared.generated.resources.project_details_menu_archive
import archeonotex.shared.generated.resources.project_details_menu_delete
import archeonotex.shared.generated.resources.project_details_menu_edit
import archeonotex.shared.generated.resources.project_details_menu_unarchive
import archeonotex.shared.generated.resources.project_details_tab_overview
import archeonotex.shared.generated.resources.project_details_tab_reports
import archeonotex.shared.generated.resources.project_details_tab_sites
import archeonotex.shared.generated.resources.report_generate
import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.ReminderType
import com.app.archeonotex.domain.model.SyncStatus
import com.app.archeonotex.presentation.components.OverviewTab
import com.app.archeonotex.presentation.components.projects.ProjectDetailsCard
import com.app.archeonotex.presentation.components.reports.ReportTab
import com.app.archeonotex.presentation.components.sites.SiteTab
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ReminderUiItem
import com.app.archeonotex.presentation.ui.items.SiteUiItem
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
                sites = listOf(
                    SiteUiItem(
                        id = Uuid.random(),
                        title = "Biskupin 4",
                        azp = "AZP 45-35/12",
                        noteCount = 3,
                        artifactCount = 2,
                        lastEntry = "15.10.2026",
                    )
                ),
                reminders = listOf(
                    ReminderUiItem(
                        id = Uuid.random(),
                        title = "Sprawozdanie",
                        type = ReminderType.CUSTOM,
                        dateText = "03.12.2026"
                    )
                )
            ),
            onAction = { },
            onEditProject = { },
            onSiteClick = { },
            onAddSite = { },
            onAddReminder = { },
            onEditReminder = { },
            onReportClick = { },
            onNavigateBack = {}
        )
    }
}


private enum class ProjectTab(val title: StringResource) {
    SITES(Res.string.project_details_tab_sites),
    OVERVIEW(Res.string.project_details_tab_overview),
    REPORTS(Res.string.project_details_tab_reports)
}

@Composable
fun ProjectDetailsScreen(
    state: ProjectDetailsState,
    onAction: (ProjectDetailsAction) -> Unit,
    onEditProject: () -> Unit,
    onSiteClick: (String) -> Unit,
    onAddSite: () -> Unit,
    onAddReminder: () -> Unit,
    onEditReminder: (String) -> Unit,
    onReportClick: (String) -> Unit,
    onNavigateBack: () -> Unit
){


    var selectedTab by rememberSaveable { mutableStateOf(ProjectTab.SITES) }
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
                ProjectTab.SITES -> AddFab(
                    description = stringResource(Res.string.project_details_fab_add_site),
                    onClick = onAddSite
                )
                ProjectTab.OVERVIEW -> AddFab(
                    description = stringResource(Res.string.project_details_fab_add_reminder),
                    onClick = onAddReminder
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

                        val isArchived = state.project?.isArchived == true
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(
                                        if (isArchived) Res.string.project_details_menu_unarchive
                                        else Res.string.project_details_menu_archive
                                    )
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                    contentDescription = null
                                )
                            },
                            enabled = state.project != null,
                            onClick = {
                                expanded = false
                                onAction(ProjectDetailsAction.OnArchiveToggle)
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
                ProjectTab.SITES -> SiteTab(
                    sites = state.sites,
                    onSiteClick = onSiteClick,
                    modifier = Modifier.weight(1f)
                )
                ProjectTab.OVERVIEW -> OverviewTab(
                    state = state,
                    onEditReminder = onEditReminder,
                    onReminderDismiss = {onAction(ProjectDetailsAction.OnReminderDismiss(it))},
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