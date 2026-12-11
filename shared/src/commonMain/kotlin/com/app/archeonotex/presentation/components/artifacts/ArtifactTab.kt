package com.app.archeonotex.presentation.components.artifacts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.project_details_empty_artifacts_description
import archeonotex.shared.generated.resources.project_details_empty_artifacts_title
import com.app.archeonotex.presentation.components.EmptyState
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.ArtifactUiItem
import org.jetbrains.compose.resources.stringResource

@Composable
fun ArtifactTab(
    artifacts: List<ArtifactUiItem>,
    onArtifactClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = AppTheme.spacing

    if (artifacts.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth()) {
            EmptyState(
                icon = Icons.Outlined.Inventory2,
                title = stringResource(Res.string.project_details_empty_artifacts_title),
                description = stringResource(Res.string.project_details_empty_artifacts_description),
                modifier = Modifier.padding(horizontal = spacing.screenHorizontal, vertical = spacing.large)
            )
        }
        return
    }

    ArtifactList(
        artifacts = artifacts,
        onArtifactClick = onArtifactClick,
        modifier = modifier,
        contentPadding = PaddingValues(
            start = spacing.screenHorizontal,
            end = spacing.screenHorizontal,
            top = spacing.large,
            bottom = spacing.large
        )
    )
}