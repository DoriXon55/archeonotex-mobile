package com.app.archeonotex.cache

import app.cash.sqldelight.db.SqlDriver
import com.app.archeonotex.db.DriverFactory

class IOSDatabaseDriverFactory : DriverFactory {
    override fun createDriver(): SqlDriver {
        return NativeSqliteDriver(AppDatabase.Schema, "launch.db")
    }
}