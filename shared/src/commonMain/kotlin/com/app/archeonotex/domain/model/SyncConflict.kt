package com.app.archeonotex.domain.model

import com.app.archeonotex.domain.error.Error
import kotlin.time.Instant

enum class ConflictEntity(val wire: String) {
    PROJECT("project"),
    SITE("site"),
    NOTE("note"),
    ARTIFACT("artifact"),
    REMINDER("reminder"),
    NOTE_PHOTO("note_photo"),
    ARTIFACT_PHOTO("artifact_photo"),
    OTHER("");

    companion object {
        fun fromWire(value: String): ConflictEntity = entries.firstOrNull { it.wire == value } ?: OTHER
    }
}


data class SyncConflict(
    val id: Long,
    val entity: ConflictEntity,
    val entityId: String,
    val reason: String,
    val local: Map<String, String?>,
    val server: Map<String, String?>,
    val localDeleted: Boolean,
    val serverDeleted: Boolean,
    val createdAt: Instant,
) {

    val canRestore: Boolean
        get() = !serverDeleted && (localDeleted || entity in EDITABLE)

    private companion object {
        val EDITABLE = setOf(ConflictEntity.PROJECT, ConflictEntity.SITE, ConflictEntity.NOTE, ConflictEntity.ARTIFACT, ConflictEntity.REMINDER)
    }
}

enum class ConflictError : Error {
    NOT_FOUND,

    DELETED_ON_SERVER,

    UNKNOWN,
}