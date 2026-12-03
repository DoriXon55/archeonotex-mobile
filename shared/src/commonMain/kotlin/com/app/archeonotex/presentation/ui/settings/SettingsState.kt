package com.app.archeonotex.presentation.ui.settings

import com.app.archeonotex.data.sync.SyncReport
import com.app.archeonotex.domain.error.AccountError
import com.app.archeonotex.domain.photo.DriveProblem
import com.app.archeonotex.domain.photo.DriveStatus
import kotlin.time.Instant

data class SettingsState(
    val isLoading: Boolean = true,
    val accountName: String? = null,
    val accountEmail: String? = null,
    val isGoogleAccount: Boolean = false,
    val sessionExpired: Boolean = false,
    val isSigningIn: Boolean = false,
    val accountProblem: AccountError? = null,
    val showSignOutDialog: Boolean = false,
    val canSync: Boolean = false,
    val isSyncing: Boolean = false,
    val pendingCount: Int = 0,
    val rejectedCount: Int = 0,
    val conflictCount: Int = 0,
    val lastSyncAt: Instant? = null,
    val lastReport: SyncReport? = null,
    val lastReportAt: Instant? = null,
    val drive: DriveStatus = DriveStatus(),
    val isConnectingDrive: Boolean = false,
    val driveProblem: DriveProblem? = null,
    val showDeleteAccountDialog: Boolean = false,
    val showDeleteLocalDataDialog: Boolean = false,
    val isDeletingAccount: Boolean = false,
    val isDeletingLocalData: Boolean = false,
    val dataProblem: AccountError? = null,
) {
    val isDeletingData: Boolean get() = isDeletingAccount || isDeletingLocalData
}