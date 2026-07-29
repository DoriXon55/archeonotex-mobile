package com.app.archeonotex.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.app.archeonotex.ArcheoNoteXDatabase

actual class DriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(ArcheoNoteXDatabase.Schema, context, "test.db")
    }
}