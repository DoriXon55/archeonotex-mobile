package com.app.archeonotex.presentation.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.settings_delete_account_done
import archeonotex.shared.generated.resources.settings_delete_local_done
import com.app.archeonotex.domain.error.AccountError
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.photo.DriveProblem
import com.app.archeonotex.domain.photo.PhotoSyncRepository
import com.app.archeonotex.domain.repository.account.AccountDataRepository
import com.app.archeonotex.domain.repository.sync.SyncRepository
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.UiEvent
import com.app.archeonotex.presentation.components.showError
import com.app.archeonotex.presentation.util.DriveConsentResult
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
    private val snackbar: SnackbarController,
    private val photoSync: PhotoSyncRepository,
    private val accountData: AccountDataRepository,
) : ViewModel() {


    private data class AccountUi (
        val isSigningIn: Boolean = false,
        val problem: AccountError? = null,
        val showSignOutDialog: Boolean = false,
        val showDeleteAccountDialog: Boolean = false,
        val showDeleteLocalDataDialog: Boolean = false,
        val isDeletingAccount: Boolean = false,
        val isDeletingLocalData: Boolean = false,
        val dataProblem: AccountError? = null,
    )

    private val accountUi = MutableStateFlow(AccountUi())

    private data class DriveUi(
        val isConnecting: Boolean = false,
        val problem: DriveProblem? = null,
    )

    private val driveUi = MutableStateFlow(DriveUi())

    private val drive = combine(photoSync.status, driveUi) { status, ui -> status to ui }

    val state: StateFlow<SettingsState> = combine(
        userRepository.getActiveUser(),
        syncRepository.overview,
        syncRepository.runState,
        accountUi,
        drive,
    ){ user, overview, run, account, (driveStatus, driveState) ->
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
            drive = driveStatus,
            isConnectingDrive = driveState.isConnecting,
            driveProblem = driveState.problem,
            showDeleteAccountDialog = account.showDeleteAccountDialog,
            showDeleteLocalDataDialog = account.showDeleteLocalDataDialog,
            isDeletingAccount = account.isDeletingAccount,
            isDeletingLocalData = account.isDeletingLocalData,
            dataProblem = account.dataProblem,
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

            SettingsAction.OnOpenConflictsClick -> Unit

            SettingsAction.OnConnectDriveClick -> driveUi.update { it.copy(isConnecting = true, problem = null) }
            is SettingsAction.OnDriveConsentResult -> onDriveConsentResult(action.result)
            SettingsAction.OnDisconnectDriveClick -> {
                photoSync.disconnect()
                driveUi.update { DriveUi() }
            }

            SettingsAction.OnDeleteAccountClick ->
                accountUi.update { it.copy(showDeleteAccountDialog = true, dataProblem = null) }
            SettingsAction.OnDeleteAccountDismiss -> accountUi.update { it.copy(showDeleteAccountDialog = false) }
            SettingsAction.OnDeleteAccountConfirm -> deleteServerAccount()

            SettingsAction.OnDeleteLocalDataClick ->
                accountUi.update { it.copy(showDeleteLocalDataDialog = true, dataProblem = null) }
            SettingsAction.OnDeleteLocalDataDismiss -> accountUi.update { it.copy(showDeleteLocalDataDialog = false) }
            SettingsAction.OnDeleteLocalDataConfirm -> deleteLocalData()
        }
    }

    private fun deleteServerAccount() {
        if (accountUi.value.isDeletingAccount || accountUi.value.isDeletingLocalData) return
        accountUi.update { it.copy(showDeleteAccountDialog = false, isDeletingAccount = true, dataProblem = null) }
        viewModelScope.launch {
            val outcome = accountData.deleteServerAccount()
            accountUi.update { it.copy(isDeletingAccount = false, dataProblem = outcome.errorOrNull()) }
            if (outcome is Result.Success) {
                // Dysk odłączyło już repozytorium; tu czyścimy tylko stan ekranu.
                driveUi.update { DriveUi() }
                snackbar.send(UiEvent.ShowSnackbar(Res.string.settings_delete_account_done))
            }
        }
    }

    private fun deleteLocalData() {
        if (accountUi.value.isDeletingAccount || accountUi.value.isDeletingLocalData) return
        accountUi.update { it.copy(showDeleteLocalDataDialog = false, isDeletingLocalData = true, dataProblem = null) }
        viewModelScope.launch {
            val outcome = accountData.deleteLocalData()
            accountUi.update { it.copy(isDeletingLocalData = false, dataProblem = outcome.errorOrNull()) }
            if (outcome is Result.Success) {
                snackbar.send(UiEvent.ShowSnackbar(Res.string.settings_delete_local_done))
            }
        }
    }

    private fun signOut() {
        accountUi.update { it.copy(showSignOutDialog = false, problem = null) }
        viewModelScope.launch {
            val outcome = userRepository.signOutGoogle()
            accountUi.update { it.copy(problem = outcome.errorOrNull()) }
            if (outcome is Result.Success) {
                photoSync.disconnect()
                driveUi.update { DriveUi() }
            }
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
    private fun onDriveConsentResult(result: DriveConsentResult) {
        when (result) {
            DriveConsentResult.Cancelled -> driveUi.update { it.copy(isConnecting = false) }
            DriveConsentResult.Failed -> driveUi.update { it.copy(isConnecting = false, problem = DriveProblem.UNKNOWN) }
            is DriveConsentResult.Granted -> viewModelScope.launch {
                val problem = when (val outcome = photoSync.connect(result.accessToken)) {
                    is Result.Success -> null
                    is Result.Error -> outcome.error
                }
                driveUi.update { it.copy(isConnecting = false, problem = problem) }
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