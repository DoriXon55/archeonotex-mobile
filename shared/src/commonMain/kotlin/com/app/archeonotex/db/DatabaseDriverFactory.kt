package com.app.archeonotex.db

import app.cash.sqldelight.db.SqlDriver

interface DatabaseDriverFactory {
    fun createDriver() : SqlDriver

}