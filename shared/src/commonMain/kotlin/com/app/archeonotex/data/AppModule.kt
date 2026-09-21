package com.app.archeonotex.data

import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.project.ProjectRepositoryImpl
import com.app.archeonotex.presentation.ui.dashboard.DashboardViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<ProjectRepository> { ProjectRepositoryImpl() }
    viewModel{ DashboardViewModel(projectRepository = get()) }


}