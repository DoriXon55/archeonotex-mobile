package com.app.archeonotex.presentation.ui.project.create

import kotlinx.datetime.LocalDate

sealed interface CreateProjectAction {
    data class OnNameChange(val value: String) : CreateProjectAction
    data class OnLocationChange(val value: String) : CreateProjectAction
    data class OnAzpNumberChange(val value: String) : CreateProjectAction
    data class OnPermitNumberChange(val value: String) : CreateProjectAction
    data class OnDescriptionChange(val value: String) : CreateProjectAction
    data class OnPermitIssuedChange(val value: LocalDate?) : CreateProjectAction
    data class OnPermitExpiresChange(val value: LocalDate?) : CreateProjectAction
    data class OnReportDeadlineChange(val value: LocalDate?) : CreateProjectAction
    data object OnSaveClick : CreateProjectAction
}

