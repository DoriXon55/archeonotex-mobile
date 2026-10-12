package com.app.archeonotex.presentation.components.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ProjectUiItem

@Composable
fun ProjectList(
    projects: List<ProjectUiItem>,
    onProjectClick: (projectId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.medium),
        contentPadding = PaddingValues(horizontal = AppTheme.spacing.screenHorizontal)
    ) {
        items(items = projects, key = { it.id.toString() }) { project ->
            ProjectCard(
                projectUiItem = project,
                onClick = { onProjectClick(project.id.toString()) },
                modifier = Modifier.fillParentMaxWidth(0.8f)
            )
        }
    }
}