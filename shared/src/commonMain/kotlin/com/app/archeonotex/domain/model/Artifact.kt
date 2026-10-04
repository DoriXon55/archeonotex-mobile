package com.app.archeonotex.domain.model

import com.app.archeonotex.db.ArtifactsEntity
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Artifact (
    val id: Uuid,
    val noteId: Uuid?,
    val projectId: Uuid,
    val userId: Uuid,
    val artifactNumber: String,
    val name: String,
    val material: String?,
    val dimensions: String?,
    val weight: Double?,
    val conditionState: String?,
    val context: String?,
    val depth: Double?,
    val latitude: Double?,
    val longitude: Double?,
    val version: Long,
    val recordedAt: Instant,
    val createdAt: Instant,
    val updatedAt: Instant,
    val syncStatus: SyncStatus,
    val deletedAt: Instant?
)

fun ArtifactsEntity.toDomain(): Artifact {
    return Artifact(
        id = Uuid.parse(this.id),
        noteId = this.note_id?.let { Uuid.parse(it) },
        projectId = Uuid.parse(this.project_id),
        userId = Uuid.parse(this.user_id),
        artifactNumber = this.artifact_number,
        name = this.name,
        material = this.material,
        dimensions = this.dimensions,
        weight = this.weight,
        conditionState = this.condition_state,
        context = this.context,
        depth = this.depth,
        latitude = this.latitude,
        longitude = this.longitude,
        version = this.version,
        recordedAt = this.recorded_at,
        deletedAt = this.deleted_at,
        createdAt = this.created_at,
        updatedAt = this.updated_at,
        syncStatus = SyncStatus.valueOf(this.sync_status),
    )
}