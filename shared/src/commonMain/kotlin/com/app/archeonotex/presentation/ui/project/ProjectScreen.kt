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
import androidx.compose.ui.tooling.preview.Preview
import com.app.archeonotex.presentation.components.ProjectColumn
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ProjectUiItem
import kotlin.uuid.Uuid


@Preview(showBackground = true, name = "Lista Projektów - Pełna")
@Composable
private fun ProjectScreenPreview() {
    AppTheme {
        ProjectScreen(
            state = ProjectState(
                isLoading = false,
                projects = listOf(
                    ProjectUiItem(
                        id = Uuid.random(),
                        title = "Wykopaliska Biskupin - Sektor 3",
                        location = "Biskupin",
                        formattedDate = "29 SEPTEMBER 2026"
                    ),
                    ProjectUiItem(
                        id = Uuid.random(),
                        title = "Ostrów Lednicki - Podgrodzie",
                        location = "Ostrów Lednicki",
                        formattedDate = "01 OCTOBER 2026"
                    ),
                    ProjectUiItem(
                        id = Uuid.random(),
                        title = "Kraków - Rynek Główny (Sonda)",
                        location = "Kraków",
                        formattedDate = "15 OCTOBER 2026"
                    )
                )
            ),
            onAction = {}
        )
    }
}

@Composable
fun ProjectScreen(
    state: ProjectState,
    onAction: (ProjectAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {},
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ){
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Dodaj nowy projekt"
                )
            }
        }
    ) {
        innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                text = "Twoje Projekty",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = AppTheme.spacing.screenHorizontal)
                    .padding(top = AppTheme.spacing.large, bottom = AppTheme.spacing.medium)
            )

            ProjectColumn(
                projects = state.projects,
                onAction = onAction,
                modifier = Modifier.fillMaxSize()
                    .padding(horizontal = AppTheme.spacing.screenHorizontal)
            )
        }

    }
}