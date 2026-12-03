package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.presentation.util.toListDateText
import kotlin.uuid.Uuid

data class ProjectUiItem(
    val id: Uuid,
    val title: String,
    val location: String?,
    val formattedDate: String
)


fun Project.toUiItem(): ProjectUiItem {
    return ProjectUiItem(
        id = this.id,
        title = this.name,
        location = this.locationName,
        formattedDate = this.updatedAt.toListDateText()
    )
}