package com.app.archeonotex.presentation.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.repository.sync.SyncRepository
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn


class SettingsViewModel (
    userRepository: UserRepository,
    private val syncRepository: SyncRepository,
    private val snackbar: SnackbarController
) : ViewModel() {

    val state: StateFlow<SettingsState> = combine(
        userRepository.getActiveUser(),
        syncRepository.overview,
        syncRepository.runState
    ){ user, overview, run ->
        SettingsState(
            isLoading = false,
            accountName = user.fullName?.takeIf { it.isNotBlank() },
            accountEmail = user.email?.takeIf { it.isNotBlank() },
            isGoogleAccount = user.provider == PROVIDER_GOOGLE,
            canSync = overview.canSync,
            isSyncing = run.isRunning,
            pendingCount = overview.pendingCount,
            rejectedCount = overview.rejectedCount,
            conflictCount = overview.conflictCount,
            lastSyncAt = overview.lastSyncAt,
            lastReport = run.lastReport,
            lastReportAt = run.finishedAt
        )

    }.catch {
        snackbar.showError(DataError.Local.UNKNOWN)
        emit(SettingsState(isLoading = false))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsState()
    )

    fun onAction(action: SettingsAction)
    {
        when(action){
            SettingsAction.OnSyncNowClick -> syncRepository.syncNow()
        }
    }

    private companion object {
        const val PROVIDER_GOOGLE = "GOOGLE"
    }


}
