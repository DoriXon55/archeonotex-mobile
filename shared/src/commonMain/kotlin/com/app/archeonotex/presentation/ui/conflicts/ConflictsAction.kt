package com.app.archeonotex.presentation.ui.conflicts

sealed interface ConflictsAction {
    data class OnKeepServerClick(val conflictId: Long) : ConflictsAction
    data class OnRestoreMineClick(val conflictId: Long) : ConflictsAction
}