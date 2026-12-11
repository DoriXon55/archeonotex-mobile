package com.app.archeonotex.presentation.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.dashboard_all_clear_title
import archeonotex.shared.generated.resources.dashboard_continue_no_entries
import archeonotex.shared.generated.resources.dashboard_continue_title
import archeonotex.shared.generated.resources.dashboard_finish_project_description
import archeonotex.shared.generated.resources.dashboard_finish_project_title
import archeonotex.shared.generated.resources.dashboard_new_project
import archeonotex.shared.generated.resources.dashboard_pending_changes
import archeonotex.shared.generated.resources.dashboard_quick_artifact
import archeonotex.shared.generated.resources.dashboard_quick_note
import archeonotex.shared.generated.resources.dashboard_reminders
import archeonotex.shared.generated.resources.dashboard_reminders_auto_hint
import archeonotex.shared.generated.resources.dashboard_start_description
import archeonotex.shared.generated.resources.dashboard_start_label
import archeonotex.shared.generated.resources.dashboard_start_step_entries_description
import archeonotex.shared.generated.resources.dashboard_start_step_entries_title
import archeonotex.shared.generated.resources.dashboard_start_step_project_description
import archeonotex.shared.generated.resources.dashboard_start_step_project_title
import archeonotex.shared.generated.resources.dashboard_start_step_site_description
import archeonotex.shared.generated.resources.dashboard_start_step_site_title
import archeonotex.shared.generated.resources.dashboard_start_title
import archeonotex.shared.generated.resources.nav_dashboard
import archeonotex.shared.generated.resources.project_details_fab_add_artifact
import archeonotex.shared.generated.resources.project_details_fab_add_note
import archeonotex.shared.generated.resources.project_details_fab_add_site
import archeonotex.shared.generated.resources.site_card_last_entry
import com.app.archeonotex.domain.repository.project.DEADLINE_REMINDER_DAYS_BEFORE
import com.app.archeonotex.presentation.components.AppCard
import com.app.archeonotex.presentation.components.AppIconTile
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.AppSecondaryButton
import com.app.archeonotex.presentation.components.ListSectionHeader
import com.app.archeonotex.presentation.components.reminders.reminderGroup
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.NeutralOnSurfaceSubtle
import com.app.archeonotex.presentation.theme.SemanticSuccess
import com.app.archeonotex.presentation.theme.SemanticSuccessLight
import com.app.archeonotex.presentation.ui.items.ProjectUiItem
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

private const val AppName = "ArcheoNoteX"

@Composable
fun DashboardScreen(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
    onProjectClick: (projectId: String) -> Unit,
    onSiteClick: (siteId: String) -> Unit,
    onCreateProjectClick: () -> Unit,
    modifier: Modifier = Modifier,
    onAddSiteClick: ((projectId: String) -> Unit)? = null,
    onAddNoteClick: ((siteId: String) -> Unit)? = null,
    onAddArtifactClick: ((siteId: String) -> Unit)? = null,
    onPendingChangesClick: (() -> Unit)? = null,
) {
    if (state.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        DashboardContent(
            state = state,
            onAction = onAction,
            onProjectClick = onProjectClick,
            onSiteClick = onSiteClick,
            onCreateProjectClick = onCreateProjectClick,
            onAddSiteClick = onAddSiteClick,
            onAddNoteClick = onAddNoteClick,
            onAddArtifactClick = onAddArtifactClick,
            onPendingChangesClick = onPendingChangesClick,
            modifier = modifier
        )
    }
}

@Composable
private fun DashboardContent(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
    onProjectClick: (projectId: String) -> Unit,
    onSiteClick: (siteId: String) -> Unit,
    onCreateProjectClick: () -> Unit,
    onAddSiteClick: ((projectId: String) -> Unit)?,
    onAddNoteClick: ((siteId: String) -> Unit)?,
    onAddArtifactClick: ((siteId: String) -> Unit)?,
    onPendingChangesClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val spacing = AppTheme.spacing
    val site = state.continueSite
    val unfinishedProject = state.recentProjects.firstOrNull()
    val isFirstRun = site == null && unfinishedProject == null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = spacing.screenHorizontal,
            end = spacing.screenHorizontal,
            top = spacing.small,
            bottom = spacing.large
        )
    ) {
        item(key = "header") {
            DashboardHeader(
                pendingCount = state.pendingCount,
                onPendingChangesClick = onPendingChangesClick
            )
        }

        item(key = "title") {
            Text(
                text = stringResource(Res.string.nav_dashboard),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .padding(top = spacing.small)
                    .semantics { heading() }
            )
        }

        when {
            site != null -> item(key = "continue") {
                ContinueSiteCard(
                    site = site,
                    onClick = { onSiteClick(site.siteId) },
                    onAddNote = onAddNoteClick?.let { add -> { add(site.siteId) } },
                    onAddArtifact = onAddArtifactClick?.let { add -> { add(site.siteId) } },
                    modifier = Modifier.padding(top = spacing.xxl)
                )
            }

            unfinishedProject != null -> item(key = "finish-project") {
                val projectId = unfinishedProject.id.toString()
                FinishProjectCard(
                    project = unfinishedProject,
                    onClick = { onProjectClick(projectId) },
                    onAddSite = onAddSiteClick?.let { add -> { add(projectId) } },
                    modifier = Modifier.padding(top = spacing.xxl)
                )
            }

            else -> {
                item(key = "start") {
                    StartCard(
                        onCreateProjectClick = onCreateProjectClick,
                        modifier = Modifier.padding(top = spacing.xxl)
                    )
                }
                item(key = "start-hint") {
                    RemindersHint(modifier = Modifier.padding(top = spacing.xxl))
                }
            }
        }

        if (!isFirstRun) {
            item(key = "reminders-header") {
                ListSectionHeader(
                    title = stringResource(Res.string.dashboard_reminders),
                    count = state.activeReminders.size.takeIf { it > 0 },
                    modifier = Modifier.padding(top = spacing.xxl, bottom = spacing.small)
                )
            }
            if (state.activeReminders.isEmpty()) {
                item(key = "reminders-empty") {
                    AllClearCard()
                }
            } else {
                reminderGroup(
                    reminders = state.activeReminders,
                    onDismiss = { onAction(DashboardAction.OnDismissReminderClick(it)) }
                )
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    pendingCount: Int,
    onPendingChangesClick: (() -> Unit)?,
) {
    val spacing = AppTheme.spacing
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = spacing.touchTarget),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = AppName,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onBackground,
            modifier = Modifier.weight(1f)
        )
        if (pendingCount > 0) {
            Row(
                modifier = Modifier
                    .heightIn(min = spacing.touchTarget)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.outlineVariant, CircleShape)
                    .then(
                        if (onPendingChangesClick != null) {
                            Modifier.clickable(role = Role.Button, onClick = onPendingChangesClick)
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = spacing.large),
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudUpload,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(spacing.iconButton)
                )
                Text(
                    text = pluralStringResource(Res.plurals.dashboard_pending_changes, pendingCount, pendingCount),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ContinueSiteCard(
    site: ContinueSiteUiItem,
    onClick: () -> Unit,
    onAddNote: (() -> Unit)?,
    onAddArtifact: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing

    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(spacing.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(spacing.large)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onClick),
                horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)
                ) {
                    Text(
                        text = stringResource(Res.string.dashboard_continue_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = NeutralOnSurfaceSubtle
                    )
                    Text(
                        text = site.siteLabel,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = site.projectName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = site.lastEntry
                            ?.let { stringResource(Res.string.site_card_last_entry, it) }
                            ?: stringResource(Res.string.dashboard_continue_no_entries),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ChevronIcon()
            }

            if (onAddNote != null || onAddArtifact != null) {
                val addNoteLabel = stringResource(Res.string.project_details_fab_add_note)
                val addArtifactLabel = stringResource(Res.string.project_details_fab_add_artifact)
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                    if (onAddNote != null) {
                        AppPrimaryButton(
                            text = stringResource(Res.string.dashboard_quick_note),
                            icon = Icons.Default.Add,
                            onClick = onAddNote,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { contentDescription = addNoteLabel }
                        )
                    }
                    if (onAddArtifact != null) {
                        AppSecondaryButton(
                            text = stringResource(Res.string.dashboard_quick_artifact),
                            icon = Icons.Default.Add,
                            onClick = onAddArtifact,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { contentDescription = addArtifactLabel }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinishProjectCard(
    project: ProjectUiItem,
    onClick: () -> Unit,
    onAddSite: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing

    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(spacing.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(spacing.large)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onClick),
                horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)
                ) {
                    Text(
                        text = stringResource(Res.string.dashboard_finish_project_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = NeutralOnSurfaceSubtle
                    )
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(Res.string.dashboard_finish_project_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ChevronIcon()
            }

            if (onAddSite != null) {
                AppPrimaryButton(
                    text = stringResource(Res.string.project_details_fab_add_site),
                    icon = Icons.Default.Add,
                    onClick = onAddSite,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StartCard(
    onCreateProjectClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing

    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(spacing.large)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                Text(
                    text = stringResource(Res.string.dashboard_start_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = NeutralOnSurfaceSubtle
                )
                Text(
                    text = stringResource(Res.string.dashboard_start_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Text(
                text = stringResource(Res.string.dashboard_start_description),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                StartStep(
                    number = 1,
                    title = Res.string.dashboard_start_step_project_title,
                    description = Res.string.dashboard_start_step_project_description
                )
                StartStep(
                    number = 2,
                    title = Res.string.dashboard_start_step_site_title,
                    description = Res.string.dashboard_start_step_site_description
                )
                StartStep(
                    number = 3,
                    title = Res.string.dashboard_start_step_entries_title,
                    description = Res.string.dashboard_start_step_entries_description
                )
            }
            AppPrimaryButton(
                text = stringResource(Res.string.dashboard_new_project),
                icon = Icons.Default.Add,
                onClick = onCreateProjectClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StartStep(
    number: Int,
    title: StringResource,
    description: StringResource,
) {
    val spacing = AppTheme.spacing

    Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RemindersHint(modifier: Modifier = Modifier) {
    val spacing = AppTheme.spacing

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.small)
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(spacing.iconSmall)
        )
        Text(
            text = remindersHintText(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AllClearCard(modifier: Modifier = Modifier) {
    val spacing = AppTheme.spacing

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(spacing.large),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        AppIconTile(
            icon = Icons.Default.Check,
            container = SemanticSuccessLight,
            tint = SemanticSuccess,
            shape = CircleShape
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(Res.string.dashboard_all_clear_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = remindersHintText(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun remindersHintText(): String =
    pluralStringResource(
        Res.plurals.dashboard_reminders_auto_hint,
        DEADLINE_REMINDER_DAYS_BEFORE,
        DEADLINE_REMINDER_DAYS_BEFORE
    )

@Composable
private fun ChevronIcon() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = NeutralOnSurfaceSubtle,
        modifier = Modifier.size(AppTheme.spacing.iconMedium)
    )
}

@Preview
@Composable
private fun DashboardScreenPreview() {
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DashboardScreen(
                state = DashboardState(
                    isLoading = false,
                    pendingCount = 4,
                    continueSite = ContinueSiteUiItem(
                        siteId = "1",
                        siteLabel = "Biskupin – Sektor 3",
                        projectName = "Wykopaliska Biskupin",
                        lastEntry = "11.12.2026"
                    )
                ),
                onAction = {},
                onProjectClick = {},
                onSiteClick = {},
                onCreateProjectClick = {},
                onAddNoteClick = {},
                onAddArtifactClick = {},
                onPendingChangesClick = {}
            )
        }
    }
}

@Preview
@Composable
private fun DashboardFirstRunPreview() {
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DashboardScreen(
                state = DashboardState(isLoading = false),
                onAction = {},
                onProjectClick = {},
                onSiteClick = {},
                onCreateProjectClick = {}
            )
        }
    }
}

@Preview
@Composable
private fun DashboardProjectWithoutSitePreview() {
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DashboardScreen(
                state = DashboardState(
                    isLoading = false,
                    recentProjects = listOf(
                        ProjectUiItem(
                            id = Uuid.random(),
                            title = "Wykopaliska Biskupin",
                            location = "Biskupin",
                            formattedDate = "11.12.2026"
                        )
                    )
                ),
                onAction = {},
                onProjectClick = {},
                onSiteClick = {},
                onCreateProjectClick = {},
                onAddSiteClick = {}
            )
        }
    }
}