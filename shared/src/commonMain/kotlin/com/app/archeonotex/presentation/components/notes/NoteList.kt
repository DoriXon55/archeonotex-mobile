package com.app.archeonotex.presentation.components.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.NoteUiItem

@Composable
fun NoteList(
    notes: List<NoteUiItem>,
    onNoteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)
    ) {
        items(notes, key = { it.id.toString() }) { note ->
            NoteCard(
                noteUiItem = note,
                onClick = { onNoteClick(note.id.toString()) },
                modifier = Modifier.animateItem()
            )
        }
    }
}