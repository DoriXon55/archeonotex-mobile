package com.app.archeonotex.db

import android.content.Context
import com.app.archeonotex.AppModule
import kotlin.getValue

class AppModule(
    private val context: Context
) : AppModule {
    private val db by lazy {
        ArcheoNoteXDatabase(
            driver = DatabaseDriverFactory(context).create()
        )
    }
    override fun provideDataSource() = DataSource(db)
}