package com.app.archeonotex.db

import app.cash.sqldelight.db.SqlDriver
import com.app.archeonotex.ArcheoNoteXDatabase

expect class DriverFactory {
    fun createDriver() : SqlDriver
}
fun createDatabase(driverFactory: DriverFactory) : ArcheoNoteXDatabase {
    val driver = driverFactory.createDriver()
    return ArcheoNoteXDatabase(driver)
}