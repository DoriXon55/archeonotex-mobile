package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.presentation.util.toListDateText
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
        formattedDate = this.updatedAt.toListDateText(),
        context = this.context,
        artifactNumber = this.artifactNumber
    )
}