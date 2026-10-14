package com.app.archeonotex.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.app.archeonotex.presentation.components.projects.ProjectCard
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ProjectUiItem

@Composable
fun ProjectColumn(
    projects: List<ProjectUiItem>,
    onProjectClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.medium),
        contentPadding = PaddingValues(vertical = AppTheme.spacing.screenVertical),
    ) {
        items(projects, key = { it.id.toString() }) { project ->
            ProjectCard(
                projectUiItem = project,
                onClick = { onProjectClick(project.id.toString()) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}