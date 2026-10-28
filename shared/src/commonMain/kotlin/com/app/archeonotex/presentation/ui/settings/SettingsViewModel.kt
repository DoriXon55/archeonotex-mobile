package com.app.archeonotex.presentation.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.archeonotex.domain.error.AccountError
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.repository.sync.SyncRepository
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import com.app.archeonotex.presentation.util.GoogleSignInResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch



class SettingsViewModel (
    private val userRepository: UserRepository,
    private val syncRepository: SyncRepository,
    private val snackbar: SnackbarController
) : ViewModel() {


    private data class AccountUi (
        val isSigningIn: Boolean = false,
        val problem: AccountError? = null,
        val showSignOutDialog: Boolean = false
    )

    private val accountUi = MutableStateFlow(AccountUi())

    val state: StateFlow<SettingsState> = combine(
        userRepository.getActiveUser(),
        syncRepository.overview,
        syncRepository.runState,
        accountUi
    ){ user, overview, run, account ->
        SettingsState(
            isLoading = false,
            accountName = user.fullName?.takeIf { it.isNotBlank() },
            accountEmail = user.email?.takeIf { it.isNotBlank() },
            isGoogleAccount = user.provider == PROVIDER_GOOGLE,
            sessionExpired = user.provider == PROVIDER_GOOGLE && !overview.canSync,
            isSigningIn = account.isSigningIn,
            accountProblem = account.problem,
            showSignOutDialog = account.showSignOutDialog,
            canSync = overview.canSync,
            isSyncing = run.isRunning,
            pendingCount = overview.pendingCount,
            rejectedCount = overview.rejectedCount,
            conflictCount = overview.conflictCount,
            lastSyncAt = overview.lastSyncAt,
            lastReport = run.lastReport,
            lastReportAt = run.finishedAt,

            )

    }.catch {
        snackbar.showError(DataError.Local.UNKNOWN)
        emit(SettingsState(isLoading = false))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsState()
    )

    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.OnSyncNowClick -> syncRepository.syncNow()

            SettingsAction.OnSignInClick -> accountUi.update { it.copy(isSigningIn = true, problem = null) }
            is SettingsAction.OnGoogleSignInResult -> onGoogleSignInResult(action.result)

            SettingsAction.OnSignOutClick -> accountUi.update { it.copy(showSignOutDialog = true, problem = null) }
            SettingsAction.OnSignOutDismiss -> accountUi.update { it.copy(showSignOutDialog = false) }
            SettingsAction.OnSignOutConfirm -> signOut()
        }
    }

    private fun signOut() {
        accountUi.update { it.copy(showSignOutDialog = false, problem = null) }
        viewModelScope.launch {
            val outcome = userRepository.signOutGoogle()
            accountUi.update { it.copy(problem = outcome.errorOrNull()) }
        }
    }


    private fun onGoogleSignInResult(result: GoogleSignInResult) {
        when (result) {
            GoogleSignInResult.Cancelled -> accountUi.update { it.copy(isSigningIn = false) }
            is GoogleSignInResult.Failed -> accountUi.update { it.copy(isSigningIn = false, problem = result.error) }
            is GoogleSignInResult.Success -> viewModelScope.launch {
                val outcome = userRepository.signInWithGoogle(result.identity)
                accountUi.update { it.copy(isSigningIn = false, problem = outcome.errorOrNull()) }
            }
        }

    }
    private fun EmptyResult<AccountError>.errorOrNull(): AccountError? = when (this) {
        is Result.Success -> null
        is Result.Error -> error
    }



    private companion object {
        const val PROVIDER_GOOGLE = "GOOGLE"
    }


}