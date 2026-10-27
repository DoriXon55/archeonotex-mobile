package com.app.archeonotex.domain.repository.project

import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.data.util.newEntityId
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.model.ReminderType
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlin.time.Instant

internal const val DEADLINE_REMINDER_DAYS_BEFORE = 14

internal data class ExistingDeadlineReminder(
    val id: String,
    val remindAt: LocalDate,
    val isDismissed: Boolean,
)

internal sealed interface DeadlinePlan {
    data object Keep : DeadlinePlan
    data class Create(val remindAt: LocalDate) : DeadlinePlan
    data class Move(val id: String, val remindAt: LocalDate, val reactivate: Boolean) : DeadlinePlan
    data class Remove(val id: String) : DeadlinePlan
}

internal fun planDeadlineReminder(existing: ExistingDeadlineReminder?, deadline: LocalDate?): DeadlinePlan {
    if (deadline == null) return if (existing == null) DeadlinePlan.Keep else DeadlinePlan.Remove(existing.id)
    val remindAt = deadline.minus(DEADLINE_REMINDER_DAYS_BEFORE, DateTimeUnit.DAY)
    return when {
        existing == null -> DeadlinePlan.Create(remindAt)
        existing.remindAt == remindAt -> DeadlinePlan.Keep
        // Nowy termin = nowe przypomnienie: jeśli stare było już odhaczone, wraca na listę.
        else -> DeadlinePlan.Move(existing.id, remindAt, reactivate = existing.isDismissed)
    }
}

internal fun ArcheoNoteX.syncDeadlineReminders(
    userId: String,
    projectId: String,
    permitExpiresAt: LocalDate?,
    reportDeadlineAt: LocalDate?,
    titles: DeadlineTitles,
    now: Instant,
    outbox: OutboxRecorder,
) {
    syncDeadlineReminder(userId, projectId, ReminderType.PERMIT_EXPIRY, permitExpiresAt, titles.permitExpiry, now, outbox)
    syncDeadlineReminder(userId, projectId, ReminderType.REPORT_DEADLINE, reportDeadlineAt, titles.reportDeadline, now, outbox)
}

data class DeadlineTitles(val permitExpiry: String, val reportDeadline: String)

private fun ArcheoNoteX.syncDeadlineReminder(
    userId: String,
    projectId: String,
    type: ReminderType,
    deadline: LocalDate?,
    title: String,
    now: Instant,
    outbox: OutboxRecorder,
) {
    val queries = remindersQueries
    val existing = queries.getProjectReminderByType(projectId = projectId, userId = userId, type = type.name)
        .executeAsOneOrNull()
    val plan = planDeadlineReminder(
        existing = existing?.let { ExistingDeadlineReminder(it.id, it.remind_at, it.is_dismissed) },
        deadline = deadline,
    )
    when (plan) {
        DeadlinePlan.Keep -> Unit

        is DeadlinePlan.Create -> {
            val id = newEntityId()
            queries.insertReminder(
                id = id,
                projectId = projectId,
                userId = userId,
                title = title,
                description = null,
                type = type.name,
                remindAt = plan.remindAt,
                daysBefore = DEADLINE_REMINDER_DAYS_BEFORE.toLong(),
                now = now,
            )
            outbox.record(SyncEntityType.REMINDER, id, SyncOperation.CREATE)
        }

        is DeadlinePlan.Move -> {
            val current = requireNotNull(existing)
            queries.updateReminder(
                title = current.title,
                description = current.description,
                type = current.type,
                remindAt = plan.remindAt,
                daysBefore = DEADLINE_REMINDER_DAYS_BEFORE.toLong(),
                updatedAt = now,
                id = plan.id,
                userId = userId,
            )
            if (plan.reactivate) {
                queries.updateReminderStatus(isDismissed = false, updatedAt = now, id = plan.id, userId = userId)
            }
            outbox.record(SyncEntityType.REMINDER, plan.id, SyncOperation.UPDATE)
        }

        is DeadlinePlan.Remove -> {
            queries.softDeleteReminder(deletedAt = now, updatedAt = now, id = plan.id, userId = userId)
            outbox.record(SyncEntityType.REMINDER, plan.id, SyncOperation.DELETE)
        }
    }
}