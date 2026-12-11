package com.app.archeonotex.presentation.components.notes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.project_details_empty_notes_description
import archeonotex.shared.generated.resources.project_details_empty_notes_title
import com.app.archeonotex.presentation.components.EmptyState
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.NoteUiItem
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoteTab(
    notes: List<NoteUiItem>,
    onNoteClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = AppTheme.spacing

    if (notes.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth()) {
            EmptyState(
                icon = Icons.Outlined.EditNote,
                title = stringResource(Res.string.project_details_empty_notes_title),
                description = stringResource(Res.string.project_details_empty_notes_description),
                modifier = Modifier.padding(horizontal = spacing.screenHorizontal, vertical = spacing.large)
            )
        }
        return
    }

    NoteList(
        notes = notes,
        onNoteClick = onNoteClick,
        modifier = modifier,
        contentPadding = PaddingValues(
            start = spacing.screenHorizontal,
            end = spacing.screenHorizontal,
            top = spacing.large,
            bottom = spacing.large
        )
    )
}