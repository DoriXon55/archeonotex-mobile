package com.app.archeonotex.presentation.ui.artifact.create

import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.GeoPoint
import com.app.archeonotex.domain.model.dtos.artifact.toDecimalOrNull
import kotlin.uuid.Uuid


internal fun CreateArtifactState.applyTo(artifact: Artifact): Artifact = artifact.copy(
    siteId = Uuid.parse(siteId),
    artifactNumber = number.trim(),
    name = name.trim(),
    material = material.trim().ifBlank { null },
    dimensions = dimensions.trim().ifBlank { null },
    weight = weight.toDecimalOrNull(),
    depth = depth.toDecimalOrNull(),
    conditionState = condition.trim().ifBlank { null },
    context = context.trim().ifBlank { null },
    latitude = location?.latitude,
    longitude = location?.longitude,
    recordedAt = recordedAt,
)

internal fun Artifact.toFormState(current: CreateArtifactState): CreateArtifactState {
    val lat = latitude
    val lon = longitude
    return current.copy(
        siteId = siteId.toString(),
        number = artifactNumber,
        name = name,
        context = context.orEmpty(),
        depth = depth?.toInputText().orEmpty(),
        weight = weight?.toInputText().orEmpty(),
        material = material.orEmpty(),
        dimensions = dimensions.orEmpty(),
        condition = conditionState.orEmpty(),
        recordedAt = recordedAt,
        location = if (lat != null && lon != null) GeoPoint(lat, lon) else null,
        isLoading = false,
    )
}

internal fun Double.toInputText(): String =
    if (this % 1.0 == 0.0 && this < 1e15) toLong().toString() else toString()