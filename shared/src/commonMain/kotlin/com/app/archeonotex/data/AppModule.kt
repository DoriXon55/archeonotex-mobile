package com.app.archeonotex.data

import com.app.archeonotex.data.sync.ActiveUserSyncGate
import com.app.archeonotex.data.sync.SqlDelightSyncStore
import com.app.archeonotex.data.sync.SyncApi
import com.app.archeonotex.data.sync.SyncEngine
import com.app.archeonotex.data.sync.SyncGate
import com.app.archeonotex.data.sync.SyncStore
import com.app.archeonotex.data.sync.UnavailableSyncApi
import com.app.archeonotex.db.Database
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
import com.app.archeonotex.domain.repository.sync.SyncRepository
import com.app.archeonotex.domain.repository.sync.SyncRepositoryImpl
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.domain.repository.user.UserRepositoryImpl
import com.app.archeonotex.presentation.components.DefaultSnackbarController
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.ui.artifact.ArtifactViewModel
import com.app.archeonotex.presentation.ui.artifact.create.CreateArtifactViewModel
import com.app.archeonotex.presentation.ui.dashboard.DashboardViewModel
import com.app.archeonotex.presentation.ui.note.NoteViewModel
import com.app.archeonotex.presentation.ui.note.create.CreateNoteViewModel
import com.app.archeonotex.presentation.ui.project.ProjectViewModel
import com.app.archeonotex.presentation.ui.project.create.CreateProjectViewModel
import com.app.archeonotex.presentation.ui.project.details.ProjectDetailsViewModel
import com.app.archeonotex.presentation.ui.reminder.create.CreateReminderViewModel
import com.app.archeonotex.presentation.ui.settings.SettingsViewModel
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
    single<SyncGate> { ActiveUserSyncGate(db = get(), preferences = get()) }
    single<SyncApi> { UnavailableSyncApi() }
    single {
        SyncEngine(
            api = get(),
            store = get(),
            deviceId = get<AppPreferences>().deviceId,
            gate = get()
        )
    }
    single<SyncRepository> {
        SyncRepositoryImpl(
            db = get(),
            preferences = get(),
            engine = get(),
            gate = get()
        )
    }




    single {
        ProjectRepositoryImpl(db = get(), preferences = get())
    } bind ProjectRepository::class

    single<UserRepositoryImpl> {
        UserRepositoryImpl(db = get(), preferences = get())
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


    viewModelOf(::CreateReminderViewModel)
    viewModelOf(::DashboardViewModel)
    viewModelOf(::ProjectViewModel)
    viewModelOf(::CreateProjectViewModel)
    viewModelOf(::ProjectDetailsViewModel)
    viewModelOf(::CreateNoteViewModel)
    viewModelOf(::NoteViewModel)
    viewModelOf(::ArtifactViewModel)
    viewModelOf(::CreateNoteViewModel)
    viewModelOf(::CreateArtifactViewModel)
    viewModelOf(::SettingsViewModel)


}