package com.app.archeonotex.presentation.components.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.app.archeonotex.presentation.components.AppCard
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.tabularNumbers
import com.app.archeonotex.presentation.ui.items.NoteUiItem

@Composable
fun NoteCard(
    noteUiItem: NoteUiItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTheme.spacing.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.extraSmall)
        ) {
            Text(
                text = noteUiItem.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = noteUiItem.formattedDate,
                style = MaterialTheme.typography.bodyMedium.tabularNumbers,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}