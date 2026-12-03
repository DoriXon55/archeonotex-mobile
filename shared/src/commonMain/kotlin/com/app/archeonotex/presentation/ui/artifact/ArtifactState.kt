package com.app.archeonotex.presentation.ui.artifact

import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.presentation.ui.items.PhotoUiItem

data class ArtifactState(
    val isLoading: Boolean = true,
    val artifact: Artifact? = null,
    val siteLabel: String? = null,
    val isDeleting: Boolean = false,
    val photos: List<PhotoUiItem> = emptyList(),
)