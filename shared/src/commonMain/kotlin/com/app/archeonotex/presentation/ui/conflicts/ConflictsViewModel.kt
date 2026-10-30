package com.app.archeonotex.presentation.ui.conflicts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.conflict_error_deleted
import archeonotex.shared.generated.resources.conflict_error_unknown
import archeonotex.shared.generated.resources.conflict_restored
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.ConflictError
import com.app.archeonotex.domain.repository.sync.ConflictRepository
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.UiEvent
import com.app.archeonotex.presentation.ui.items.toUiItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConflictsViewModel(
    private val conflictRepository: ConflictRepository,
    private val snackbar: SnackbarController,
) : ViewModel() {

    private val busyIds = MutableStateFlow<Set<Long>>(emptySet())

    val state: StateFlow<ConflictsState> = combine(conflictRepository.getUnresolvedConflicts(), busyIds) { conflicts, busy ->
        ConflictsState(isLoading = false, conflicts = conflicts.map { it.toUiItem() }, busyIds = busy)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ConflictsState(),
    )

    fun onAction(action: ConflictsAction) {
        when (action) {
            is ConflictsAction.OnKeepServerClick -> resolve(action.conflictId, restored = false) {
                conflictRepository.keepServerVersion(action.conflictId)
            }
            is ConflictsAction.OnRestoreMineClick -> resolve(action.conflictId, restored = true) {
                conflictRepository.restoreLocalVersion(action.conflictId)
            }
        }
    }

    private fun resolve(id: Long, restored: Boolean, block: suspend () -> EmptyResult<ConflictError>) {
        if (id in busyIds.value) return
        busyIds.update { it + id }
        viewModelScope.launch {
            val result = block()
            busyIds.update { it - id }
            when (result) {
                is Result.Success -> if (restored) snackbar.send(UiEvent.ShowSnackbar(Res.string.conflict_restored))
                is Result.Error -> snackbar.send(
                    UiEvent.ShowSnackbar(
                        if (result.error == ConflictError.DELETED_ON_SERVER) Res.string.conflict_error_deleted else Res.string.conflict_error_unknown,
                        isError = true,
                    )
                )
            }
        }
    }
}