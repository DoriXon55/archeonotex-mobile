package com.app.archeonotex.presentation.components.photos

import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.drive_problem_needs_consent
import archeonotex.shared.generated.resources.drive_problem_no_internet
import archeonotex.shared.generated.resources.drive_problem_rate_limited
import archeonotex.shared.generated.resources.drive_problem_server
import archeonotex.shared.generated.resources.drive_problem_storage_full
import archeonotex.shared.generated.resources.drive_problem_unavailable
import archeonotex.shared.generated.resources.drive_problem_unknown
import archeonotex.shared.generated.resources.drive_problem_wrong_account
import archeonotex.shared.generated.resources.photo_error_no_app
import archeonotex.shared.generated.resources.photo_error_no_space
import archeonotex.shared.generated.resources.photo_error_unknown
import archeonotex.shared.generated.resources.photo_error_unreadable
import com.app.archeonotex.domain.photo.DriveProblem
import com.app.archeonotex.domain.photo.PhotoError
import org.jetbrains.compose.resources.StringResource


fun PhotoError.toUiText(): StringResource = when (this) {
    PhotoError.UNREADABLE -> Res.string.photo_error_unreadable
    PhotoError.NO_SPACE -> Res.string.photo_error_no_space
    PhotoError.NO_APP -> Res.string.photo_error_no_app
    PhotoError.UNKNOWN -> Res.string.photo_error_unknown
}

fun DriveProblem.toUiText(): StringResource = when (this) {
    DriveProblem.NEEDS_CONSENT -> Res.string.drive_problem_needs_consent
    DriveProblem.WRONG_ACCOUNT -> Res.string.drive_problem_wrong_account
    DriveProblem.NO_INTERNET -> Res.string.drive_problem_no_internet
    DriveProblem.STORAGE_FULL -> Res.string.drive_problem_storage_full
    DriveProblem.RATE_LIMITED -> Res.string.drive_problem_rate_limited
    DriveProblem.SERVER_ERROR -> Res.string.drive_problem_server
    DriveProblem.UNAVAILABLE -> Res.string.drive_problem_unavailable
    DriveProblem.UNKNOWN -> Res.string.drive_problem_unknown
}