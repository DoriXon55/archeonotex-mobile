package com.app.archeonotex.presentation.components.artifacts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ArtifactUiItem

@Composable
fun ArtifactList(
    artifacts: List<ArtifactUiItem>,
    onArtifactClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)
    ) {
        items(artifacts, key = { it.id.toString() }) { artifact ->
            ArtifactCard(
                artifactUiItem = artifact,
                onClick = { onArtifactClick(artifact.id.toString()) },
                modifier = Modifier.animateItem()
            )
        }
    }
}