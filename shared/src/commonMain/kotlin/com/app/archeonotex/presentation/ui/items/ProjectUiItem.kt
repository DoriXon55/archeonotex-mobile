package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Project
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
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
        formattedDate = "${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).date} ${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).month} ${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).year}"
    )
}