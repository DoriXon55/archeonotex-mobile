package com.app.archeonotex.db

internal class Database(databaseDriverFactory: DatabaseDriverFactory) {
    private val database = ArcheoNoteX(databaseDriverFactory.createDriver())
    private val dbQuery = database.appDarabaseQueries

}