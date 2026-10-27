package com.app.archeonotex.presentation.ui.project.create

import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.dtos.project.trimmedOrNull


internal fun Project.toFormState(current: CreateProjectState): CreateProjectState = current.copy(
    name = name,
    locationName = locationName.orEmpty(),
    azpNumber = azpNumber.orEmpty(),
    permitNumber = permitNumber.orEmpty(),
    description = description.orEmpty(),
    permitIssuedAt = permitIssuedAt,
    permitExpiresAt = permitExpiresAt,
    reportDeadlineAt = reportDeadlineAt,
    isLoading = false,
)

internal fun CreateProjectState.applyTo(project: Project): Project = project.copy(
    name = name.trim(),
    locationName = locationName.trimmedOrNull(),
    azpNumber = azpNumber.trimmedOrNull(),
    permitNumber = permitNumber.trimmedOrNull(),
    description = description.trimmedOrNull(),
    permitIssuedAt = permitIssuedAt,
    permitExpiresAt = permitExpiresAt,
    reportDeadlineAt = reportDeadlineAt,
)