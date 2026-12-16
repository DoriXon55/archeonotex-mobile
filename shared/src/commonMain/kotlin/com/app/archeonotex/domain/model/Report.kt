package com.app.archeonotex.domain.model

import com.app.archeonotex.db.ReportsEntity
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Report (
    val id: Uuid,
    val projectId: Uuid,
    val userId: Uuid,
    val title: String,
    val localPath: String?,
    val status: ReportStatus,
    val generatedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
    val siteCount: Int? = null,
    val noteCount: Int? = null,
    val artifactCount: Int? = null,
)

fun ReportsEntity.toDomain() : Report {
    return Report(
        id = Uuid.parse(this.id),
        projectId = Uuid.parse(this.project_id),
        userId = Uuid.parse(this.user_id),
        title = this.title,
        localPath = this.local_path,
        status = ReportStatus.valueOf(this.status),
        generatedAt = this.generated_at,
        createdAt = this.created_at,
        updatedAt = this.updated_at,
        siteCount = this.site_count?.toInt(),
        noteCount = this.note_count?.toInt(),
        artifactCount = this.artifact_count?.toInt(),
    )
}