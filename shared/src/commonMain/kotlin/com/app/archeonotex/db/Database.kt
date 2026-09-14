package com.app.archeonotex.db

import com.app.archeonotex.db.ArcheoNoteX

internal class Database(databaseDriverFactory: DatabaseDriverFactory) {
    private val database = ArcheoNoteX(
        databaseDriverFactory.createDriver(),
        sync_conflictsAdapter = TODO(),
        sync_outboxAdapter = TODO(),
        ProjectEntityAdapter = TODO()
    )

}