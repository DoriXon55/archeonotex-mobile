package com.app.archeonotex.data.sync

import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.sync_error_local_storage
import archeonotex.shared.generated.resources.sync_error_no_internet
import archeonotex.shared.generated.resources.sync_error_protocol
import archeonotex.shared.generated.resources.sync_error_rate_limited
import archeonotex.shared.generated.resources.sync_error_server
import archeonotex.shared.generated.resources.sync_error_timeout
import archeonotex.shared.generated.resources.sync_error_unauthorized
import archeonotex.shared.generated.resources.sync_error_unknown
import archeonotex.shared.generated.resources.sync_error_upgrade_required
import org.jetbrains.compose.resources.StringResource

fun SyncError.toUiText(): StringResource = when (this) {
    SyncError.NO_INTERNET -> Res.string.sync_error_no_internet
    SyncError.TIMEOUT -> Res.string.sync_error_timeout
    SyncError.SERVER_ERROR -> Res.string.sync_error_server
    SyncError.RATE_LIMITED -> Res.string.sync_error_rate_limited
    SyncError.UNAUTHORIZED -> Res.string.sync_error_unauthorized
    SyncError.UPGRADE_REQUIRED -> Res.string.sync_error_upgrade_required
    SyncError.PROTOCOL -> Res.string.sync_error_protocol
    SyncError.LOCAL_STORAGE -> Res.string.sync_error_local_storage
    SyncError.UNKNOWN -> Res.string.sync_error_unknown
}
