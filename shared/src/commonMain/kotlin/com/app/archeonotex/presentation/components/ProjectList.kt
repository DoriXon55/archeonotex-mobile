package com.app.archeonotex.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(projects)
        {
            project ->
            ProjectCard(
                projectUiItem = project,
                onClick = {onAction(DashboardAction.OnProjectClick(project.id))}
            )
        }
    }
}