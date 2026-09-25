package com.app.archeonotex.domain.error

import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.error_disk_full
import archeonotex.shared.generated.resources.error_no_internet
import archeonotex.shared.generated.resources.error_not_found
import archeonotex.shared.generated.resources.error_server
import archeonotex.shared.generated.resources.error_timeout
import archeonotex.shared.generated.resources.error_unknown
import org.jetbrains.compose.resources.StringResource

sealed interface DataError : Error {
    enum class Network : DataError {
        REQUEST_TIMEOUT,
        NO_INTERNET,
        SERVER_ERROR,
        UNKNOWN
    }
    enum class Local : DataError{
        DISK_FULL,
        NOT_FOUND,
        UNKNOWN
    }
}


fun DataError.toUiText(): StringResource{
    return when(this)
    {
        DataError.Local.DISK_FULL -> Res.string.error_disk_full
        DataError.Local.NOT_FOUND -> Res.string.error_not_found
        DataError.Network.NO_INTERNET -> Res.string.error_no_internet
        DataError.Network.SERVER_ERROR -> Res.string.error_server
        DataError.Network.REQUEST_TIMEOUT -> Res.string.error_timeout
        DataError.Local.UNKNOWN, DataError.Network.UNKNOWN -> Res.string.error_unknown
    }
}