package com.app.archeonotex.presentation.ui.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.dashboard_new_project
import archeonotex.shared.generated.resources.nav_projects
import archeonotex.shared.generated.resources.project_empty_active
import archeonotex.shared.generated.resources.project_empty_archived
import archeonotex.shared.generated.resources.project_filter_active
import archeonotex.shared.generated.resources.project_filter_archived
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
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddProjectClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(Res.string.dashboard_new_project),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Text(
                text = stringResource(Res.string.nav_projects),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .padding(horizontal = AppTheme.spacing.screenHorizontal)
                    .padding(top = AppTheme.spacing.large, bottom = AppTheme.spacing.medium),
            )

            Row(
                modifier = Modifier.padding(horizontal = AppTheme.spacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
            ) {
                FilterChip(
                    selected = !state.showArchived,
                    onClick = { onFilterChange(false) },
                    label = { Text(stringResource(Res.string.project_filter_active)) },
                )
                FilterChip(
                    selected = state.showArchived,
                    onClick = { onFilterChange(true) },
                    label = { Text(stringResource(Res.string.project_filter_archived)) },
                )
            }

            if (!state.isLoading && state.projects.isEmpty()) {
                Text(
                    text = stringResource(
                        if (state.showArchived) Res.string.project_empty_archived
                        else Res.string.project_empty_active
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(horizontal = AppTheme.spacing.screenHorizontal)
                        .padding(top = AppTheme.spacing.large),
                )
            } else {
                ProjectColumn(
                    projects = state.projects,
                    onProjectClick = onProjectClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = AppTheme.spacing.screenHorizontal),
                )
            }
        }
    }
}