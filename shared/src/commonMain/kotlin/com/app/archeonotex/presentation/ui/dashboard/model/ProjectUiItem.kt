package com.app.archeonotex.presentation.ui.dashboard.model

import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.onboarding_btn_next
import com.app.archeonotex.domain.model.Project
import kotlin.uuid.Uuid

data class ProjectUiItem(
    val id: Uuid,
    val title: String,
    val location: String,
    val formattedDate: String
)


fun Project.toUiItem(): ProjectUiItem {
    return ProjectUiItem(
        id = this.id,
        title = this.name,
        location = this.locationName ?: "Brak lokalizacji",
        formattedDate = "${this.updatedAt.date.day}.${this.updatedAt.date.month}.${this.updatedAt.date.year}"
    )
}