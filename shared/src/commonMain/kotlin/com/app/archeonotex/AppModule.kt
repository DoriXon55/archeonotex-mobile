package com.app.archeonotex

interface AppModule {
    fun provideDataSource() : DataSource
}