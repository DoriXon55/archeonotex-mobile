package com.app.archeonotex.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable data object OnboardingScreen : Route
    @Serializable data object DashboardScreen : Route
    @Serializable data class ArtifactScreen(val artifactId: String) : Route
    @Serializable data class NoteScreen(val noteId: String) : Route
    @Serializable data object SettingsScreen : Route

    @Serializable data object ProjectScreen : Route

    @Serializable data class ProjectDetailsScreen(val projectId: String) : Route
    @Serializable data class SiteDetailsScreen(val siteId: String) : Route
    @Serializable data class CreateSiteScreen(val siteId: String? = null, val projectId: String) : Route
    @Serializable data class CreateProjectScreen(val projectId: String? = null) : Route
    @Serializable data class CreateArtifactScreen(val artifactId: String? = null, val siteId: String) : Route
    @Serializable data class CreateNoteScreen(val noteId: String? = null, val siteId: String) : Route
    @Serializable data class CreateReminderScreen(val reminderId: String? = null, val projectId: String) : Route
    @Serializable data class ReportScreen(val reportId: String) : Route
    @Serializable data object ConflictsScreen : Route

}