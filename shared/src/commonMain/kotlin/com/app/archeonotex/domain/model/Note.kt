package com.app.archeonotex.domain.model

import com.app.archeonotex.db.NotesEntity
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Note (
    val id: Uuid,
    val projectId: Uuid,
    val userId: Uuid,
    val title: String,
    val content: String?,
    val latitude: Double?,
    val longitude: Double?,
    val altitude: Double?,
    val recordedAt: Instant,
    val syncStatus: SyncStatus,
    val version: Long,
    val deletedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant
)

fun NotesEntity.toDomain(): Note {
    return Note(
        id = Uuid.parse(this.id),
        projectId = Uuid.parse(this.project_id),
        userId = Uuid.parse(this.user_id),
        title = this.title,
        content = this.content,
        latitude = this.latitude,
        longitude = this.longitude,
        altitude = this.altitude,
        recordedAt = this.recorded_at,
        syncStatus = SyncStatus.valueOf(this.sync_status),
        version = this.version,
        deletedAt = this.deleted_at,
        createdAt = this.created_at,
        updatedAt = this.updated_at,
    )
}