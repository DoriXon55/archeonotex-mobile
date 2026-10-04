package com.app.archeonotex.domain.model

import com.app.archeonotex.db.RemindersEntity
import kotlinx.datetime.LocalDate
import kotlin.time.Instant
import kotlin.uuid.Uuid

enum class ReminderType { PERMIT_EXPIRY, REPORT_DEADLINE, CUSTOM }

data class Reminder (
    val id: Uuid,
    val projectId: Uuid,
    val userId: Uuid,
    val title: String,
    val description: String?,
    val type: ReminderType,
    val remindAt: LocalDate,
    val daysBefore: Int?,
    val isDismissed: Boolean,
    val syncStatus: SyncStatus,
    val version: Long,
    val deletedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant
)

fun RemindersEntity.toDomain(): Reminder {
    return Reminder(
        id = Uuid.parse(this.id),
        projectId = Uuid.parse(this.project_id),
        userId = Uuid.parse(this.user_id),
        title = this.title,
        description = this.description,
        type = ReminderType.valueOf(this.type),
        remindAt = this.remind_at,
        daysBefore = this.days_before?.toInt(),
        isDismissed = this.is_dismissed,
        syncStatus = SyncStatus.valueOf(this.sync_status),
        deletedAt = this.deleted_at,
        createdAt = this.created_at,
        updatedAt = this.updated_at,
        version = this.version
    )
}