package com.app.archeonotex.presentation.ui.note

import com.app.archeonotex.domain.model.Note

data class NoteState(
    val isLoading: Boolean = true,
    val note: Note? = null,
    val isDeleting: Boolean = false,
)