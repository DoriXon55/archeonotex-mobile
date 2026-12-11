package com.app.archeonotex.presentation.ui.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.dashboard_new_project
import archeonotex.shared.generated.resources.nav_projects
import archeonotex.shared.generated.resources.project_empty_active
import archeonotex.shared.generated.resources.project_empty_active_description
import archeonotex.shared.generated.resources.project_empty_archived
import archeonotex.shared.generated.resources.project_empty_archived_description
import archeonotex.shared.generated.resources.project_filter_active
import archeonotex.shared.generated.resources.project_filter_archived
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.AppSegmentedControl
import com.app.archeonotex.presentation.components.EmptyState
import com.app.archeonotex.presentation.components.ProjectColumn
import com.app.archeonotex.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProjectScreen(
    state: ProjectState,
    onProjectClick: (String) -> Unit,
    onAddProjectClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFilterChange: (archived: Boolean) -> Unit = {},
) {
    val spacing = AppTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = spacing.screenHorizontal)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.large),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.nav_projects),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            AppPrimaryButton(
                text = stringResource(Res.string.dashboard_new_project),
                icon = Icons.Default.Add,
                onClick = onAddProjectClick,
                modifier = Modifier.height(spacing.touchTarget)
            )
        }

        Spacer(Modifier.height(spacing.large))

        AppSegmentedControl(
            options = listOf(
                stringResource(Res.string.project_filter_active),
                stringResource(Res.string.project_filter_archived)
            ),
            selectedIndex = if (state.showArchived) 1 else 0,
            onSelect = { index -> onFilterChange(index == 1) }
        )

        if (!state.isLoading && state.projects.isEmpty()) {
            EmptyState(
                icon = if (state.showArchived) Icons.Outlined.Archive else Icons.Outlined.Folder,
                title = stringResource(
                    if (state.showArchived) Res.string.project_empty_archived
                    else Res.string.project_empty_active
                ),
                description = stringResource(
                    if (state.showArchived) Res.string.project_empty_archived_description
                    else Res.string.project_empty_active_description
                ),
                modifier = Modifier.padding(top = spacing.large),
            )
        } else {
            ProjectColumn(
                projects = state.projects,
                onProjectClick = onProjectClick,
                contentPadding = PaddingValues(top = spacing.large, bottom = spacing.large),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}