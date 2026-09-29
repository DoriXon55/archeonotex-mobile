package com.app.archeonotex.domain.model

import com.app.archeonotex.db.RemindersEntity
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.uuid.Uuid

data class Reminder (
    val id: Uuid,
    val projectId: Uuid,
    val userId: Uuid,
    val title: String,
    val description: String?,
    val type: String, // TODO: make enum with reports types
    val remindAt: LocalDate,
    val daysBefore: Int?,
    val isDismissed: Boolean,
    val syncStatus: SyncStatus,
    val deletedAt: LocalDateTime?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime


)

fun RemindersEntity.toDomain(): Reminder {
    return Reminder(
        id = Uuid.parse(this.id),
        projectId = Uuid.parse(this.project_id),
        userId = Uuid.parse(this.user_id),
        title = this.title,
        description = this.description,
        type = this.type,
        remindAt = this.remind_at,
        daysBefore = this.days_before?.toInt(),
        isDismissed = this.is_dismissed,
        syncStatus = SyncStatus.valueOf(this.sync_status),
        deletedAt = this.deleted_at?.toLocalDateTime(TimeZone.currentSystemDefault()),
        createdAt = this.created_at.toLocalDateTime(TimeZone.currentSystemDefault()),
        updatedAt = this.updated_at.toLocalDateTime(TimeZone.currentSystemDefault())
    )
}