package com.app.archeonotex.domain.error

import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.error_disk_full
import archeonotex.shared.generated.resources.error_duplicate
import archeonotex.shared.generated.resources.error_location_gps_disabled
import archeonotex.shared.generated.resources.error_location_permission_denied
import archeonotex.shared.generated.resources.error_location_timeout
import archeonotex.shared.generated.resources.error_location_unknown
import archeonotex.shared.generated.resources.error_no_internet
import archeonotex.shared.generated.resources.error_not_found
import archeonotex.shared.generated.resources.error_server
import archeonotex.shared.generated.resources.error_speech_busy
import archeonotex.shared.generated.resources.error_speech_language_unavailable
import archeonotex.shared.generated.resources.error_speech_no_match
import archeonotex.shared.generated.resources.error_speech_not_available
import archeonotex.shared.generated.resources.error_speech_permission_denied
import archeonotex.shared.generated.resources.error_speech_unknown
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

    enum class Local : DataError {
        DISK_FULL,
        NOT_FOUND,
        DUPLICATE,
        UNKNOWN
    }

    enum class Location : DataError {
        PERMISSION_DENIED,
        GPS_DISABLED,
        TIMEOUT,
        UNKNOWN
    }

    enum class Speech : DataError {
        NOT_AVAILABLE,
        PERMISSION_DENIED,
        LANGUAGE_UNAVAILABLE,
        NO_MATCH,
        BUSY,
        UNKNOWN
    }
}

fun DataError.toUiText(): StringResource {
    return when (this) {
        DataError.Local.DISK_FULL -> Res.string.error_disk_full
        DataError.Local.NOT_FOUND -> Res.string.error_not_found
        DataError.Local.DUPLICATE -> Res.string.error_duplicate


        DataError.Network.NO_INTERNET -> Res.string.error_no_internet
        DataError.Network.SERVER_ERROR -> Res.string.error_server
        DataError.Network.REQUEST_TIMEOUT -> Res.string.error_timeout

        DataError.Location.PERMISSION_DENIED -> Res.string.error_location_permission_denied
        DataError.Location.GPS_DISABLED -> Res.string.error_location_gps_disabled
        DataError.Location.TIMEOUT -> Res.string.error_location_timeout
        DataError.Location.UNKNOWN -> Res.string.error_location_unknown

        DataError.Speech.NOT_AVAILABLE -> Res.string.error_speech_not_available
        DataError.Speech.PERMISSION_DENIED -> Res.string.error_speech_permission_denied
        DataError.Speech.LANGUAGE_UNAVAILABLE -> Res.string.error_speech_language_unavailable
        DataError.Speech.NO_MATCH -> Res.string.error_speech_no_match
        DataError.Speech.BUSY -> Res.string.error_speech_busy
        DataError.Speech.UNKNOWN -> Res.string.error_speech_unknown

        DataError.Local.UNKNOWN, DataError.Network.UNKNOWN -> Res.string.error_unknown
    }
}