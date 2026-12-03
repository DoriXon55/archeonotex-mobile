package com.app.archeonotex.presentation.ui.site.details

import com.app.archeonotex.domain.model.Site
import com.app.archeonotex.presentation.ui.items.ArtifactUiItem
import com.app.archeonotex.presentation.ui.items.NoteUiItem

data class SiteDetailsState(
    val isLoading: Boolean = true,
    val site: Site? = null,
    val projectName: String? = null,
    val notes: List<NoteUiItem> = emptyList(),
    val artifacts: List<ArtifactUiItem> = emptyList(),
    val isDeleting: Boolean = false,
)