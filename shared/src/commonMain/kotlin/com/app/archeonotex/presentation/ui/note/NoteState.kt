package com.app.archeonotex.presentation.ui.note

import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.presentation.ui.items.PhotoUiItem

data class NoteState(
    val isLoading: Boolean = true,
    val note: Note? = null,
    val siteLabel: String? = null,
    val isDeleting: Boolean = false,
    val photos: List<PhotoUiItem> = emptyList(),
)