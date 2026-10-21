package com.app.archeonotex.domain.model.dtos.project

import com.app.archeonotex.presentation.ui.project.create.CreateProjectState
import kotlinx.datetime.LocalDate

data class NewProject(
    val name: String,
    val description: String? = null,
    val azpNumber: String? = null,
    val permitNumber: String? = null,
    val permitIssuedAt: LocalDate? = null,
    val permitExpiresAt: LocalDate? = null,
    val reportDeadlineAt: LocalDate? = null,
    val locationName: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)


fun CreateProjectState.toNewProject() = NewProject(
    name = name.trim(),
    description = description.trimmedOrNull(),
    azpNumber = azpNumber.trimmedOrNull(),
    permitNumber = permitNumber.trimmedOrNull(),
    permitIssuedAt = permitIssuedAt,
    permitExpiresAt = permitExpiresAt,
    reportDeadlineAt = reportDeadlineAt,
    locationName = locationName.trimmedOrNull()
    // TODO: longitude and latitude when gps added
)

fun CreateProjectState.hasExpiryBeforeIssue(): Boolean {
    val issued = permitIssuedAt ?: return false
    val expires = permitExpiresAt ?: return false
    return expires < issued
}

fun String.trimmedOrNull(): String? = trim().ifEmpty { null }
