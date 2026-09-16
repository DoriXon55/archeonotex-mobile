package com.app.archeonotex.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.dashboard.DashboardAction
import com.app.archeonotex.presentation.ui.dashboard.model.ProjectUiItem


@Composable
fun ProjectList(
    projects: List<ProjectUiItem>,
    onAction: (DashboardAction) -> Unit,
    modifier: Modifier = Modifier
    )
{
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.medium),
        contentPadding = PaddingValues(horizontal = AppTheme.spacing.screenHorizontal)
    ) {
        items(projects)
        {
            project ->
            ProjectCard(
                projectUiItem = project,
                onClick = {onAction(DashboardAction.OnProjectClick(project.id))},
                modifier = Modifier.fillParentMaxWidth(0.8f)
                )
        }
    }
}