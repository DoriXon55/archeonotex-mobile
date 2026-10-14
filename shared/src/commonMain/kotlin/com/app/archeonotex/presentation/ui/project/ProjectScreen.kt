package com.app.archeonotex.presentation.ui.project

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.app.archeonotex.presentation.components.ProjectColumn
import com.app.archeonotex.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource




@Composable
fun ProjectScreen(
    state: ProjectState,
    onProjectClick: (String) -> Unit,
    onAddProjectClick: () -> Unit,
    modifier: Modifier = Modifier,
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
