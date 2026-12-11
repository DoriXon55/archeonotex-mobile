package com.app.archeonotex.presentation.components.artifacts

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
import com.app.archeonotex.presentation.theme.NeutralOnSurfaceSubtle
import com.app.archeonotex.presentation.theme.tabularNumbers
import com.app.archeonotex.presentation.ui.items.ArtifactUiItem

@Composable
fun ArtifactCard(
    artifactUiItem: ArtifactUiItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val details = listOfNotNull(
        artifactUiItem.context?.takeIf { it.isNotBlank() },
        artifactUiItem.formattedDate
    ).joinToString(" · ")

    AppCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTheme.spacing.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.extraSmall)
        ) {
            Text(
                text = artifactUiItem.artifactNumber,
                style = MaterialTheme.typography.labelLarge.tabularNumbers,
                color = NeutralOnSurfaceSubtle
            )
            Text(
                text = artifactUiItem.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = details,
                style = MaterialTheme.typography.bodyMedium.tabularNumbers,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}