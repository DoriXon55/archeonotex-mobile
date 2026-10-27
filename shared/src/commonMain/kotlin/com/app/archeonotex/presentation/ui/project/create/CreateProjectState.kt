package com.app.archeonotex.presentation.ui.project.create

import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource

data class CreateProjectState(
    val name: String = "",
    val locationName: String = "",
    val azpNumber: String = "",
    val permitNumber: String = "",
    val description: String = "",
    val permitIssuedAt: LocalDate? = null,
    val permitExpiresAt: LocalDate? = null,
    val reportDeadlineAt: LocalDate? = null,
    val nameError: StringResource? = null,
    val permitExpiresError: StringResource? = null,
    val isSaving: Boolean = false,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
)