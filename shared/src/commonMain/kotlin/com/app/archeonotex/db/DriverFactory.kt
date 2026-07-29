package com.app.archeonotex.db

import app.cash.sqldelight.db.SqlDriver
import com.app.archeonotex.ArcheoNoteXDatabase

expect class DriverFactory {
    fun createDriver() : SqlDriver
}
fun createDatabase(driverFactory: DriverFactory) : ArcheoNoteXDatabase {
    val driver = driverFactory.createDriver()
    val database = ArcheoNoteXDatabase(driver)
    return TODO("Provide the return value")
}