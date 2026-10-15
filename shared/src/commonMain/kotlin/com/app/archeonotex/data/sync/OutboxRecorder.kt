package com.app.archeonotex.data.sync

import com.app.archeonotex.db.Sync_outboxQueries
import kotlin.time.Clock
import kotlin.uuid.Uuid

class OutboxRecorder(
    private val queries: Sync_outboxQueries,
    private val clock: Clock = Clock.System,
    private val newOpId: () -> String = { Uuid.random().toString() }
) {
    fun record(type: SyncEntityType, entityId: String, requested: SyncOperation) {
        val now = clock.now()
        val existing = queries.selectByEntity(entityType = type.wire, entityId = entityId).executeAsOneOrNull()

        if (existing == null)
        {
            queries.insertOutbox(
                entityType = type.wire,
                entityId = entityId,
                operation = requested.name,
                opId = newOpId(),
                now = now
            )
            return
        }
        queries.rewriteOutbox(
            operation = SyncOperation.merge(SyncOperation.valueOf(existing.operation), requested).name,
            opId = newOpId(),
            now = now,
            id = existing.id,
        )

    }


}