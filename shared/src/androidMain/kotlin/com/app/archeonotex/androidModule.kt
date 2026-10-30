package com.app.archeonotex

import com.app.archeonotex.data.drive.AndroidDriveAuthorizer
import com.app.archeonotex.data.drive.DriveAuthorizer
import com.app.archeonotex.data.location.AndroidLocationProvider
import com.app.archeonotex.data.photo.AndroidPhotoStorage
import com.app.archeonotex.data.report.AndroidReportFileOpener
import com.app.archeonotex.data.report.AndroidReportRenderer
import com.app.archeonotex.data.speech.AndroidSpeechToText
import com.app.archeonotex.db.AndroidDatabaseDriverFactory
import com.app.archeonotex.db.DatabaseDriverFactory
import com.app.archeonotex.domain.location.LocationProvider
import com.app.archeonotex.domain.photo.PhotoStorage
import com.app.archeonotex.domain.report.ReportFileOpener
import com.app.archeonotex.domain.report.ReportRenderer
import com.app.archeonotex.domain.speech.SpeechToText
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidModule = module {
    single<DatabaseDriverFactory> {
        AndroidDatabaseDriverFactory(context = androidContext())
    }
    single<ReportRenderer> { AndroidReportRenderer(androidContext()) }
    single<ReportFileOpener> { AndroidReportFileOpener(androidContext()) }
    single<LocationProvider> { AndroidLocationProvider(androidContext()) }
    single<SpeechToText> { AndroidSpeechToText(androidContext()) }
    single<PhotoStorage> { AndroidPhotoStorage(context = androidContext(), preferences = get()) }
    single<DriveAuthorizer> { AndroidDriveAuthorizer(androidContext()) }

}