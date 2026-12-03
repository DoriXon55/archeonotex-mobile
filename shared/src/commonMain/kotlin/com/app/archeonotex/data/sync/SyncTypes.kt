package com.app.archeonotex.data.sync

enum class SyncEntityType(val wire: String) {
    PROJECT("project"),
    SITE("site"),
    NOTE("note"),
    ARTIFACT("artifact"),
    REMINDER("reminder"),
    NOTE_PHOTO("note_photo"),
    ARTIFACT_PHOTO("artifact_photo");

    companion object {
        fun fromWire(value: String): SyncEntityType =
            entries.first { it.wire == value }
    }
}


enum class SyncOperation {
    CREATE, UPDATE, DELETE;

    companion object {
        /**
         *   CREATE   + UPDATE  = CREATE
         *   CREATE   + DELETE  = DELETE
         *   UPDATE   + UPDATE  = UPDATE
         *   UPDATE   + DELETE  = DELETE
         *   DELETE   + whatever = DELETE
         */
        fun merge(pending: SyncOperation, requested: SyncOperation): SyncOperation = when {
            pending == DELETE -> DELETE
            requested == DELETE -> DELETE
            pending == CREATE -> CREATE
            else -> UPDATE
        }
    }
}