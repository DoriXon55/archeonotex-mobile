package com.app.archeonotex

import com.app.archeonotex.db.DataSource

interface AppModule {
    fun provideDataSource() : DataSource
}