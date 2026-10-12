package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Artifact
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.uuid.Uuid

data class ArtifactUiItem(
    val id: Uuid,
    val name: String,
    val context: String?,
    val artifactNumber: String,
    val formattedDate: String
)


fun Artifact.toUiItem(): ArtifactUiItem {
    return ArtifactUiItem(
        id = this.id,
        name = this.name,
        formattedDate = "${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).date} ${
            this.updatedAt.toLocalDateTime(
                TimeZone.currentSystemDefault()
            ).month
        } ${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).year}",
        context = this.context,
        artifactNumber = this.artifactNumber
    )
}