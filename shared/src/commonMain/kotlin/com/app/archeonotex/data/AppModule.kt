package com.app.archeonotex.data

import com.app.archeonotex.db.Database
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.project.ProjectRepositoryImpl
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepositoryImpl
import com.app.archeonotex.domain.repository.user.UserRepository
import com.app.archeonotex.domain.repository.user.UserRepositoryImpl
import com.app.archeonotex.presentation.components.DefaultSnackbarController
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.ui.dashboard.DashboardViewModel
import com.app.archeonotex.presentation.ui.project.ProjectViewModel
import com.app.archeonotex.presentation.ui.project.create.CreateProjectViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val appModule = module {

    single { AppPreferences() }
    single { Database(databaseDriverFactory = get(), preferences = get()) }
    single {get<Database>().database}
    single<SnackbarController> { DefaultSnackbarController() }


    single {
        ProjectRepositoryImpl(db = get(), preferences = get())
    } bind ProjectRepository::class
    single<UserRepositoryImpl> {
        UserRepositoryImpl(db = get(), preferences = get())
    } bind UserRepository::class
    single<ReminderRepositoryImpl> {
        ReminderRepositoryImpl(db = get(), preferences = get())
    } bind ReminderRepository::class

    viewModelOf(::DashboardViewModel)
    viewModelOf(::ProjectViewModel)
    viewModelOf(::CreateProjectViewModel)


}