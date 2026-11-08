package com.app.archeonotex.domain.error

import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.account_error_different_account
import archeonotex.shared.generated.resources.account_error_in_use
import archeonotex.shared.generated.resources.account_error_invalid_token
import archeonotex.shared.generated.resources.account_error_no_active_user
import archeonotex.shared.generated.resources.account_error_no_google_account
import archeonotex.shared.generated.resources.account_error_not_configured
import archeonotex.shared.generated.resources.account_error_not_google
import archeonotex.shared.generated.resources.account_error_server
import archeonotex.shared.generated.resources.account_error_server_rejected
import archeonotex.shared.generated.resources.account_error_server_unreachable
import archeonotex.shared.generated.resources.account_error_session_expired
import archeonotex.shared.generated.resources.account_error_sync_running
import archeonotex.shared.generated.resources.account_error_unavailable
import archeonotex.shared.generated.resources.account_error_unknown
import org.jetbrains.compose.resources.StringResource

enum class AccountError : Error {
    NO_GOOGLE_ACCOUNT,

    UNAVAILABLE,

    NOT_CONFIGURED,

    INVALID_TOKEN,

    DIFFERENT_ACCOUNT,

    ACCOUNT_IN_USE,

    NO_ACTIVE_USER,

    SERVER_UNREACHABLE,

    SERVER_REJECTED,

    SERVER_ERROR,

    NOT_GOOGLE_ACCOUNT,

    SESSION_EXPIRED,

    SYNC_RUNNING,

    UNKNOWN,
}

fun AccountError.toUiText(): StringResource {
    return when (this) {
        AccountError.NO_GOOGLE_ACCOUNT -> Res.string.account_error_no_google_account
        AccountError.UNAVAILABLE -> Res.string.account_error_unavailable
        AccountError.NOT_CONFIGURED -> Res.string.account_error_not_configured
        AccountError.INVALID_TOKEN -> Res.string.account_error_invalid_token
        AccountError.DIFFERENT_ACCOUNT -> Res.string.account_error_different_account
        AccountError.ACCOUNT_IN_USE -> Res.string.account_error_in_use
        AccountError.NO_ACTIVE_USER -> Res.string.account_error_no_active_user
        AccountError.SERVER_UNREACHABLE -> Res.string.account_error_server_unreachable
        AccountError.SERVER_REJECTED -> Res.string.account_error_server_rejected
        AccountError.SERVER_ERROR -> Res.string.account_error_server
        AccountError.NOT_GOOGLE_ACCOUNT -> Res.string.account_error_not_google
        AccountError.SESSION_EXPIRED -> Res.string.account_error_session_expired
        AccountError.SYNC_RUNNING -> Res.string.account_error_sync_running
        AccountError.UNKNOWN -> Res.string.account_error_unknown
    }
}