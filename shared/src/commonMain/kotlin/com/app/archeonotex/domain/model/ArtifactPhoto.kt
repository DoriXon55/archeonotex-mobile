package com.app.archeonotex.domain.model

import com.app.archeonotex.db.ArtifactPhotosEntity
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class ArtifactPhoto (
    val id: Uuid,
    val artifactId: Uuid,
    val localPath: String?,
    val driveFileId: String?,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
    val sortOrder: Int,
    val syncStatus: SyncStatus,
    val deletedAt: Instant?,
    val createdAt: Instant
)

fun ArtifactPhotosEntity.toDomain(): ArtifactPhoto {
    return ArtifactPhoto(
        id = Uuid.parse(this.id),
        artifactId = Uuid.parse(this.artifact_id),
        localPath = this.local_path,
        driveFileId = this.drive_file_id,
        fileName = this.file_name,
        fileSize = this.file_size,
        mimeType = this.mime_type,
        sortOrder = this.sort_order.toInt(),
        syncStatus = SyncStatus.valueOf(this.sync_status),
        deletedAt = this.deleted_at,
        createdAt = this.created_at
    )
}