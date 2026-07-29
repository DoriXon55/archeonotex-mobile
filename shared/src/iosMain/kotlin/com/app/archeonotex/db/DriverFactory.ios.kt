package com.app.archeonotex.db

import app.cash.sqldelight.db.SqlDriver
import com.app.archeonotex.ArcheoNoteXDatabase

actual class DriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(ArcheoNoteXDatabase.Schema, "test.db")
    }
}