package com.app.archeonotex.presentation.ui.conflicts

import com.app.archeonotex.presentation.ui.items.ConflictUiItem

data class ConflictsState(
    val isLoading: Boolean = true,
    val conflicts: List<ConflictUiItem> = emptyList(),
    val busyIds: Set<Long> = emptySet(),
)