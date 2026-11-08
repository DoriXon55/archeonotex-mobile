package com.app.archeonotex.data

import com.app.archeonotex.data.drive.DriveApi
import com.app.archeonotex.data.drive.DrivePhotoSync
import com.app.archeonotex.data.drive.DrivePreferences
import com.app.archeonotex.data.drive.RawHttp
import com.app.archeonotex.data.remote.AccountApi
import com.app.archeonotex.data.remote.AuthApi
import com.app.archeonotex.data.remote.AuthSession
import com.app.archeonotex.data.remote.AuthTokenStore
import com.app.archeonotex.data.remote.HttpTransport
import com.app.archeonotex.data.remote.KtorHttpTransport
import com.app.archeonotex.data.remote.KtorRawHttp
import com.app.archeonotex.data.remote.RestAccountApi
import com.app.archeonotex.data.remote.ServerConfig
import com.app.archeonotex.data.remote.SettingsAuthTokenStore
import com.app.archeonotex.data.remote.createHttpClient
import com.app.archeonotex.data.sync.ActiveUserSyncGate
import com.app.archeonotex.data.sync.RestSyncApi
import com.app.archeonotex.data.sync.SqlDelightSyncStore
import com.app.archeonotex.data.sync.SyncApi
import com.app.archeonotex.data.sync.SyncEngine
import com.app.archeonotex.data.sync.SyncGate
import com.app.archeonotex.data.sync.SyncStore
import com.app.archeonotex.db.Database
import com.app.archeonotex.domain.photo.PhotoSyncRepository
import com.app.archeonotex.domain.repository.account.AccountDataRepository
import com.app.archeonotex.domain.repository.account.AccountDataRepositoryImpl
import com.app.archeonotex.domain.repository.artifact.ArtifactPhotoRepository
import com.app.archeonotex.domain.repository.artifact.ArtifactPhotoRepositoryImpl
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.artifact.ArtifactRepositoryImpl
import com.app.archeonotex.domain.repository.note.NotePhotoRepository
import com.app.archeonotex.domain.repository.note.NotePhotoRepositoryImpl
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.domain.repository.note.NoteRepositoryImpl
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.project.ProjectRepositoryImpl
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepositoryImpl
import com.app.archeonotex.domain.repository.site.SiteRepository
import com.app.archeonotex.domain.repository.site.SiteRepositoryImpl
import com.app.archeonotex.domain.repository.report.ReportRepository
import com.app.archeonotex.domain.repository.report.ReportRepositoryImpl
import com.app.archeonotex.domain.repository.sync.ConflictRepository
import com.app.archeonotex.domain.repository.sync.ConflictRepositoryImpl
import com.app.archeonotex.domain.repository.sync.SyncRepository
import com.app.archeonotex.domain.repository.sync.SyncRepositoryImpl
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.domain.repository.user.UserRepositoryImpl
import com.app.archeonotex.presentation.components.DefaultSnackbarController
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.ui.artifact.ArtifactViewModel
import com.app.archeonotex.presentation.ui.artifact.create.CreateArtifactViewModel
import com.app.archeonotex.presentation.ui.conflicts.ConflictsViewModel
import com.app.archeonotex.presentation.ui.dashboard.DashboardViewModel
import com.app.archeonotex.presentation.ui.note.NoteViewModel
import com.app.archeonotex.presentation.ui.note.create.CreateNoteViewModel
import com.app.archeonotex.presentation.ui.project.ProjectViewModel
import com.app.archeonotex.presentation.ui.project.create.CreateProjectViewModel
import com.app.archeonotex.presentation.ui.project.details.ProjectDetailsViewModel
import com.app.archeonotex.presentation.ui.reminder.create.CreateReminderViewModel
import com.app.archeonotex.presentation.ui.report.ReportViewModel
import com.app.archeonotex.presentation.ui.settings.SettingsViewModel
import com.app.archeonotex.presentation.ui.site.create.CreateSiteViewModel
import com.app.archeonotex.presentation.ui.site.details.SiteDetailsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val appModule = module {

    single { AppPreferences() }
    single { Database(databaseDriverFactory = get(), preferences = get()) }
    single {get<Database>().database}
    single<SnackbarController> { DefaultSnackbarController() }


    single { ArtifactPhotoRepositoryImpl(db = get(), preferences = get()) } bind ArtifactPhotoRepository::class
    single { NotePhotoRepositoryImpl(db = get(), preferences = get()) } bind NotePhotoRepository::class
    single<SyncStore> { SqlDelightSyncStore(db = get(), preferences = get()) }

    single { ServerConfig() }
    single { createHttpClient() }
    single<HttpTransport> { KtorHttpTransport(client = get(), config = get()) }
    single<AuthTokenStore> { SettingsAuthTokenStore() }
    single { AuthApi(transport = get()) }
    single { AuthSession(api = get(), store = get()) }

    single<SyncGate> { ActiveUserSyncGate(db = get(), preferences = get(), authSession = get()) }
    single<SyncApi> { RestSyncApi(transport = get(), session = get()) }
    single {
        SyncEngine(
            api = get(),
            store = get(),
            deviceId = get<AppPreferences>().deviceId,
            gate = get()
        )
    }
    single { DrivePreferences() }
    single<RawHttp> { KtorRawHttp(client = get()) }
    single { DriveApi(http = get()) }
    single {
        DrivePhotoSync(
            db = get(),
            preferences = get(),
            drivePrefs = get(),
            authorizer = get(),
            api = get(),
            storage = get(),
            notePhotos = get(),
            artifactPhotos = get(),
        )
    } bind PhotoSyncRepository::class

    single<SyncRepository> {
        SyncRepositoryImpl(
            db = get(),
            preferences = get(),
            engine = get(),
            gate = get(),
            authSession = get(),
            photoSync = get(),
        )
    }

    single<AccountApi> { RestAccountApi(transport = get(), session = get()) }
    single<AccountDataRepository> {
        AccountDataRepositoryImpl(
            db = get(),
            preferences = get(),
            api = get(),
            authSession = get(),
            sync = get(),
            photoSync = get(),
            photoStorage = get(),
            reportRenderer = get(),
        )
    }




    single {
        ProjectRepositoryImpl(db = get(), preferences = get())
    } bind ProjectRepository::class

    single<SiteRepositoryImpl> {
        SiteRepositoryImpl(db = get(), preferences = get())
    } bind SiteRepository::class

    single<UserRepositoryImpl> {
        UserRepositoryImpl(db = get(), preferences = get(), authSession = get())
    } bind UserRepository::class

    single<ReminderRepositoryImpl> {
        ReminderRepositoryImpl(db = get(), preferences = get())
    } bind ReminderRepository::class

    single<ArtifactRepositoryImpl> {
        ArtifactRepositoryImpl(db = get(), preferences = get())
    } bind ArtifactRepository::class

    single<NoteRepositoryImpl> {
        NoteRepositoryImpl(db = get(), preferences = get())
    } bind NoteRepository::class

    single<ReportRepositoryImpl> {
        val photoSync = get<DrivePhotoSync>()
        ReportRepositoryImpl(
            db = get(),
            preferences = get(),
            renderer = get(),
            prepareProjectPhotos = { projectId -> photoSync.downloadMissingForProject(projectId) },
        )
    } bind ReportRepository::class



    single<ConflictRepository> {
        ConflictRepositoryImpl(
            db = get(),
            preferences = get(),
            notes = get(),
            artifacts = get(),
            projects = get(),
            sites = get(),
            reminders = get(),
            notePhotos = get(),
            artifactPhotos = get(),
            reports = get(),
        )
    }


    viewModelOf(::CreateReminderViewModel)
    viewModelOf(::DashboardViewModel)
    viewModelOf(::ProjectViewModel)
    viewModelOf(::CreateProjectViewModel)
    viewModelOf(::ProjectDetailsViewModel)
    viewModelOf(::SiteDetailsViewModel)
    viewModelOf(::CreateSiteViewModel)
    viewModelOf(::CreateNoteViewModel)
    viewModelOf(::NoteViewModel)
    viewModelOf(::ArtifactViewModel)
    viewModelOf(::CreateArtifactViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::ReportViewModel)
    viewModelOf(::ConflictsViewModel)


}