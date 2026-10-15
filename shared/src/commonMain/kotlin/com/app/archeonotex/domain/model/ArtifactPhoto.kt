package com.app.archeonotex.domain.model

import com.app.archeonotex.db.ArtifactPhotosEntity
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class ArtifactPhoto (
    val id: Uuid,
    val artifactId: Uuid,
    val userId: Uuid,
    val localPath: String?,
    val driveFileId: String?,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
    val sortOrder: Int,
    val uploadStatus: UploadStatus,
    val syncStatus: SyncStatus,
    val version: Long,
    val deletedAt: Instant?,
    val driveTrashedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant
)

fun ArtifactPhotosEntity.toDomain(): ArtifactPhoto {
    return ArtifactPhoto(
        id = Uuid.parse(this.id),
        artifactId = Uuid.parse(this.artifact_id),
        userId = Uuid.parse(this.user_id),
        localPath = this.local_path,
        driveFileId = this.drive_file_id,
        fileName = this.file_name,
        fileSize = this.file_size,
        mimeType = this.mime_type,
        sortOrder = this.sort_order.toInt(),
        uploadStatus = UploadStatus.valueOf(this.upload_status),
        syncStatus = SyncStatus.valueOf(this.sync_status),
        version = this.version,
        deletedAt = this.deleted_at,
        driveTrashedAt = this.drive_trashed_at,
        createdAt = this.created_at,
        updatedAt = this.updated_at
    )
}