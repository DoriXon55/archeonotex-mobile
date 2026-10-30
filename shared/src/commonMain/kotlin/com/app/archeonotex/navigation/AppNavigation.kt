package com.app.archeonotex.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.presentation.components.NavBar
import com.app.archeonotex.presentation.components.rememberAppSnackbarHostState
import com.app.archeonotex.presentation.ui.artifact.ArtifactRootScreen
import com.app.archeonotex.presentation.ui.artifact.create.CreateArtifactRootScreen
import com.app.archeonotex.presentation.ui.conflicts.ConflictsRootScreen
import com.app.archeonotex.presentation.ui.dashboard.DashboardRootScreen
import com.app.archeonotex.presentation.ui.note.NoteRootScreen
import com.app.archeonotex.presentation.ui.note.create.CreateNoteRootScreen
import com.app.archeonotex.presentation.ui.onboarding.OnboardingScreen
import com.app.archeonotex.presentation.ui.project.ProjectRootScreen
import com.app.archeonotex.presentation.ui.project.create.CreateProjectRootScreen
import com.app.archeonotex.presentation.ui.project.details.ProjectDetailsRootScreen
import com.app.archeonotex.presentation.ui.reminder.create.CreateReminderRootScreen
import com.app.archeonotex.presentation.ui.report.ReportRootScreen
import com.app.archeonotex.presentation.ui.settings.SettingsRootScreen
import com.app.archeonotex.presentation.ui.settings.SettingsScreen
import org.koin.compose.koinInject

@Composable
fun AppNavigation() {

    val preferences = koinInject<AppPreferences>()

    val startDestination: Route = if (preferences.isOnboardingCompleted) Route.DashboardScreen else Route.OnboardingScreen
    val navController = rememberNavController()
    val snackbarHostState = rememberAppSnackbarHostState(koinInject())
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val currentTab: Route? = when {
        currentDestination?.hasRoute<Route.DashboardScreen>() == true -> Route.DashboardScreen
        currentDestination?.hasRoute<Route.ProjectScreen>() == true -> Route.ProjectScreen
        currentDestination?.hasRoute<Route.SettingsScreen>() == true -> Route.SettingsScreen
        else -> null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (currentTab != null) {
                NavBar(
                    currentRoute = currentTab,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
        ) {

            composable<Route.OnboardingScreen> {
                OnboardingScreen(
                    onFinish = {
                        preferences.isOnboardingCompleted = true
                        navController.navigate(Route.DashboardScreen) {
                            popUpTo<Route.OnboardingScreen> { inclusive = true }
                        }
                    }
                )
            }

            composable<Route.DashboardScreen> {
                DashboardRootScreen(
                    onNavigateToProject = { navController.navigate(Route.ProjectDetailsScreen(it)) },
                    onNavigateToCreateProject = { navController.navigate(Route.CreateProjectScreen()) }
                )
            }

            composable<Route.ProjectScreen> {
                ProjectRootScreen(
                    onNavigateToProjectDetailsScreen = {
                            projectId -> navController.navigate(Route.ProjectDetailsScreen(projectId = projectId))
                    },
                    onNavigateToCreateProject = {navController.navigate(Route.CreateProjectScreen())},
                )
            }

            composable<Route.ProjectDetailsScreen> { backStackEntry ->
                val projectId = backStackEntry.toRoute<Route.ProjectDetailsScreen>().projectId
                ProjectDetailsRootScreen(
                    onEditProject = { navController.navigate(Route.CreateProjectScreen(projectId)) },
                    onNavigateToCreateArtifactScreen = {
                        navController.navigate(
                            Route.CreateArtifactScreen(
                                projectId = projectId
                            )
                        )
                    },
                    onNavigateToCreateNoteScreen = {
                        navController.navigate(
                            Route.CreateNoteScreen(
                                projectId = projectId
                            )
                        )
                    },
                    onNavigateToArtifactScreen = { artifactId ->
                        navController.navigate(Route.ArtifactScreen(artifactId))
                    },
                    onNavigateToNoteScreen = { noteId ->
                        navController.navigate(Route.NoteScreen(noteId))
                    },
                    onNavigateToCreateReminderScreen = {
                        navController.navigate(
                            Route.CreateReminderScreen(
                                projectId = projectId
                            )
                        )
                    },
                    onEditReminder = { reminderId ->
                        navController.navigate(
                            Route.CreateReminderScreen(
                                reminderId = reminderId,
                                projectId = projectId
                            )
                        )
                    },
                    onNavigateToReportScreen = { reportId ->
                        navController.navigate(Route.ReportScreen(reportId))
                    },
                    onNavigateBack = {navController.popBackStack()},
                )
            }


            composable<Route.CreateProjectScreen> {
                CreateProjectRootScreen(onNavigateBack = { navController.popBackStack() })
            }

            composable<Route.CreateNoteScreen> {
                CreateNoteRootScreen(
                    onNavigateBack = {navController.popBackStack()}
                )
            }
            composable<Route.CreateArtifactScreen> {
                CreateArtifactRootScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable<Route.CreateReminderScreen> {
                CreateReminderRootScreen(
                    onNavigateBack = {navController.popBackStack()}
                )
            }

            composable<Route.NoteScreen> {
                NoteRootScreen(
                    onEditNote = { noteId, projectId ->
                        navController.navigate(Route.CreateNoteScreen(noteId = noteId, projectId = projectId))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable<Route.ArtifactScreen> {
                ArtifactRootScreen(
                    onEditArtifact = { artifactId, projectId ->
                        navController.navigate(
                            Route.CreateArtifactScreen(artifactId = artifactId, projectId = projectId)
                        )
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable<Route.ReportScreen> {
                ReportRootScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }


            composable<Route.SettingsScreen> {
                SettingsRootScreen(
                    onNavigateToConflicts = { navController.navigate(Route.ConflictsScreen) }
                )
            }

            composable<Route.ConflictsScreen> {
                ConflictsRootScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}