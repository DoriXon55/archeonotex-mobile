package com.app.archeonotex.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable data object OnboardingScreen : Route
    @Serializable data object DashboardScreen : Route
    @Serializable data object FindScreen : Route
    @Serializable data object ReportScreen : Route
    @Serializable data object NoteScreen : Route
    @Serializable data object SettingsScreen : Route

    @Serializable data object ProjectScreen : Route

    @Serializable data class ProjectDetailsScreen(val projectId: String) : Route
    @Serializable data object CreateProjectScreen : Route
}