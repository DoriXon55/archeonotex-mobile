package com.app.archeonotex.domain.model

import com.app.archeonotex.db.ProjectEntity
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.uuid.Uuid

data class Project (
    val id: Uuid,
    val userId: Uuid,
    val name: String,
    val description: String?,
    val azpNumber: String?,
    val permitNumber: String?,
    val permitIssuedAt: LocalDate?,
    val permitExpiresAt: LocalDate?,
    val reportDeadlineAt: LocalDate?,
    val latitude: Double?,
    val longitude: Double?,
    val locationName: String?,
    val isArchived: Boolean,
    val version: Long,
    val syncStatus: SyncStatus,
    val deletedAt: LocalDateTime?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

enum class SyncStatus { SYNCED, PENDING, CONFLICT }

fun ProjectEntity.toDomain(): Project {
    return Project(
        id = Uuid.parse(this.id),
        userId = Uuid.parse(this.user_id),
        name = this.name,
        description = this.description,
        azpNumber = this.azp_number,
        permitNumber = this.permit_number,
        permitIssuedAt = this.permit_issued_at,
        permitExpiresAt = this.permit_expires_at,
        reportDeadlineAt = this.report_deadline_at,
        latitude = this.latitude,
        longitude = this.longitude,
        locationName = this.location_name,

        isArchived = this.is_archived,
        syncStatus = SyncStatus.valueOf(this.sync_status),
        deletedAt = this.deleted_at?.toLocalDateTime(TimeZone.currentSystemDefault()),
        createdAt = this.created_at.toLocalDateTime(TimeZone.currentSystemDefault()),
        updatedAt = this.updated_at.toLocalDateTime(TimeZone.currentSystemDefault()),
        version = this.version
    )
}