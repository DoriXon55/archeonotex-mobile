package com.app.archeonotex.presentation.ui.site.details

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_back
import archeonotex.shared.generated.resources.common_cancel
import archeonotex.shared.generated.resources.common_more_options
import archeonotex.shared.generated.resources.project_details_delete_confirm
import archeonotex.shared.generated.resources.project_details_fab_add_artifact
import archeonotex.shared.generated.resources.project_details_fab_add_note
import archeonotex.shared.generated.resources.project_details_tab_artifacts
import archeonotex.shared.generated.resources.project_details_tab_notes
import archeonotex.shared.generated.resources.site_details_delete_message
import archeonotex.shared.generated.resources.site_details_delete_title
import archeonotex.shared.generated.resources.site_details_menu_delete
import archeonotex.shared.generated.resources.site_details_menu_edit
import archeonotex.shared.generated.resources.site_details_not_found
import com.app.archeonotex.domain.model.Site
import com.app.archeonotex.domain.model.SyncStatus
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.AppSegmentedControl
import com.app.archeonotex.presentation.components.artifacts.ArtifactTab
import com.app.archeonotex.presentation.components.notes.NoteTab
import com.app.archeonotex.presentation.components.projects.ProjectDetailsCard
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.NoteUiItem
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.uuid.Uuid

@Composable
@Preview
fun PreviewSiteDetailsScreen() {
    val now = Clock.System.now()
    AppTheme {
        SiteDetailsScreen(
            state = SiteDetailsState(
                isLoading = false,
                site = Site(
                    id = Uuid.random(), projectId = Uuid.random(), userId = Uuid.random(),
                    locality = "Tczew", name = "Stare Miasto", localityNumber = "14", azpArea = "17-45", azpNumber = "80",
                    description = null, latitude = 54.09, longitude = 18.79, version = 1, syncStatus = SyncStatus.SYNCED,
                    deletedAt = null, createdAt = now, updatedAt = now,
                ),
                projectName = "Nadzór – światłowód, Tczew",
                notes = listOf(NoteUiItem(id = Uuid.random(), title = "Wykop 1, warstwa II", formattedDate = "15.10.2026")),
            ),
            onAction = {},
            onNoteClick = {},
            onArtifactClick = {},
            onAddNote = {},
            onAddArtifact = {},
            onEditSite = {},
            onNavigateBack = {},
        )
    }
}

private enum class SiteDetailsTab(val title: StringResource) {
    NOTES(Res.string.project_details_tab_notes),
    ARTIFACTS(Res.string.project_details_tab_artifacts),
}

@Composable
fun SiteDetailsScreen(
    state: SiteDetailsState,
    onAction: (SiteDetailsAction) -> Unit,
    onNoteClick: (String) -> Unit,
    onArtifactClick: (String) -> Unit,
    onAddNote: () -> Unit,
    onAddArtifact: () -> Unit,
    onEditSite: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    val spacing = AppTheme.spacing
    var selectedTab by rememberSaveable { mutableStateOf(SiteDetailsTab.NOTES) }
    var expanded by remember { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val site = state.site
    val actionsEnabled = site != null && !state.isDeleting

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { },
                colors = topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { expanded = !expanded }, enabled = actionsEnabled) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = stringResource(Res.string.common_more_options),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.site_details_menu_edit)) },
                            leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                            onClick = {
                                expanded = false
                                onEditSite()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(Res.string.site_details_menu_delete),
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                expanded = false
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (site != null) {
                SiteBottomBar(
                    selectedTab = selectedTab,
                    enabled = !state.isDeleting,
                    onAddNote = onAddNote,
                    onAddArtifact = onAddArtifact
                )
            }
        }
    ) { innerPadding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            site == null -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.site_details_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(spacing.large),
                )
            }

            else -> Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                ProjectDetailsCard(
                    title = site.fullLabel,
                    subtitle = state.projectName,
                    latitude = site.latitude,
                    longitude = site.longitude,
                    modifier = Modifier.padding(horizontal = spacing.screenHorizontal),
                )
                site.description?.takeIf { it.isNotBlank() }?.let { description ->
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(horizontal = spacing.screenHorizontal)
                            .padding(top = spacing.small),
                    )
                }

                AppSegmentedControl(
                    options = listOf(
                        tabLabel(SiteDetailsTab.NOTES, state.notes.size),
                        tabLabel(SiteDetailsTab.ARTIFACTS, state.artifacts.size)
                    ),
                    selectedIndex = selectedTab.ordinal,
                    onSelect = { selectedTab = SiteDetailsTab.entries[it] },
                    modifier = Modifier
                        .padding(horizontal = spacing.screenHorizontal)
                        .padding(top = spacing.large)
                )

                when (selectedTab) {
                    SiteDetailsTab.NOTES -> NoteTab(
                        notes = state.notes,
                        onNoteClick = onNoteClick,
                        modifier = Modifier.weight(1f)
                    )
                    SiteDetailsTab.ARTIFACTS -> ArtifactTab(
                        artifacts = state.artifacts,
                        onArtifactClick = onArtifactClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showDeleteDialog && site != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.site_details_delete_title)) },
            text = {
                Text(
                    stringResource(
                        Res.string.site_details_delete_message,
                        site.label,
                        state.notes.size.toString(),
                        state.artifacts.size.toString(),
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onAction(SiteDetailsAction.OnDeleteConfirm)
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
private fun tabLabel(tab: SiteDetailsTab, count: Int): String {
    val title = stringResource(tab.title)
    return if (count > 0) "$title · $count" else title
}

@Composable
private fun SiteBottomBar(
    selectedTab: SiteDetailsTab,
    enabled: Boolean,
    onAddNote: () -> Unit,
    onAddArtifact: () -> Unit
) {
    val spacing = AppTheme.spacing

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = spacing.screenHorizontal,
                    end = spacing.screenHorizontal,
                    top = spacing.medium,
                    bottom = spacing.extraLarge
                ),
            contentAlignment = Alignment.Center
        ) {
            AppPrimaryButton(
                text = stringResource(
                    when (selectedTab) {
                        SiteDetailsTab.NOTES -> Res.string.project_details_fab_add_note
                        SiteDetailsTab.ARTIFACTS -> Res.string.project_details_fab_add_artifact
                    }
                ),
                icon = Icons.Default.Add,
                enabled = enabled,
                onClick = when (selectedTab) {
                    SiteDetailsTab.NOTES -> onAddNote
                    SiteDetailsTab.ARTIFACTS -> onAddArtifact
                },
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
            )
        }
    }
}