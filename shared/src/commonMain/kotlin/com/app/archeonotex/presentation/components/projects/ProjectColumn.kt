package com.app.archeonotex.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.app.archeonotex.presentation.components.projects.ProjectRow
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ProjectUiItem

@Composable
fun ProjectColumn(
    projects: List<ProjectUiItem>,
    onProjectClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(bottom = AppTheme.spacing.large),
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
    ) {
        item(key = "projects") {
            ListCard(
                items = projects,
                itemKey = { it.id.toString() }
            ) { project ->
                ProjectRow(
                    projectUiItem = project,
                    onClick = { onProjectClick(project.id.toString()) }
                )
            }
        }
    }
}