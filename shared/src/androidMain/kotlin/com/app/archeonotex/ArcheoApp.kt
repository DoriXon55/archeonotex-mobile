package com.app.archeonotex

import android.app.Application
import com.app.archeonotex.data.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ArcheoApp : Application() {
    override fun onCreate() {
        super.onCreate()


        startKoin {
            androidContext(this@ArcheoApp)
            modules(appModule, androidModule)
        }
    }
}