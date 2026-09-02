package com.app.archeonotex.presentation.ui.dashboard

sealed interface DashboardAction {
    sealed class OnProjectClick: DashboardAction
    sealed class OnSettingsClick: DashboardAction
    sealed class OnDashboardClick: DashboardAction // * Maybe refresh
}