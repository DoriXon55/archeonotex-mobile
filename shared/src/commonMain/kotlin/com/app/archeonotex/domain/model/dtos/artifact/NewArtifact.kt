package com.app.archeonotex.domain.model.dtos.artifact

import com.app.archeonotex.domain.model.GeoPoint
import com.app.archeonotex.presentation.ui.artifact.create.CreateArtifactState
import kotlin.time.Instant

data class NewArtifact(
    val projectId: String,
    val artifactNumber: String,
    val name: String,
    val material: String?,
    val dimensions: String?,
    val weight: Double?,
    val depth: Double?,
    val conditionState: String?,
    val context: String?,
    val location: GeoPoint?,
    val recordedAt: Instant,
)

fun CreateArtifactState.toNewArtifact(projectId: String): NewArtifact = NewArtifact(
    projectId = projectId,
    artifactNumber = number.trim(),
    name = name.trim(),
    material = material.trim().ifBlank { null },
    dimensions = dimensions.trim().ifBlank { null },
    weight = weight.toDecimalOrNull(),
    depth = depth.toDecimalOrNull(),
    conditionState = condition.trim().ifBlank { null },
    context = context.trim().ifBlank { null },
    location = location,
    recordedAt = recordedAt,
)


fun String.toDecimalOrNull(): Double? =
    trim()
        .replace(',', '.')
        .toDoubleOrNull()
        ?.takeIf { it.isFinite() && it >= 0.0 }
fun String.isInvalidDecimal(): Boolean = isNotBlank() && toDecimalOrNull() == null

