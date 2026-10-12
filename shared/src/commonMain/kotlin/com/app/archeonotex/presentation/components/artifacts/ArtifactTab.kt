package com.app.archeonotex.presentation.components.artifacts

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ArtifactUiItem

@Composable
fun ArtifactTab(
    artifacts: List<ArtifactUiItem>,
    onArtifactClick: (String) -> Unit,
    modifier: Modifier = Modifier
){

    ArtifactList(
        artifacts = artifacts,
        onArtifactClick =  onArtifactClick,
        contentPadding = PaddingValues(
            start = AppTheme.spacing.screenHorizontal,
            end = AppTheme.spacing.screenHorizontal,
            top = 12.dp,
            bottom = 88.dp
        )
    )
}