package com.app.archeonotex.navigation

import androidx.compose.runtime.Composable


import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.presentation.ui.dashboard.DashboardScreen
import com.app.archeonotex.presentation.ui.onboarding.OnboardingScreen



@Composable
fun AppNavigation()
{
    val preferences = AppPreferences()
    val startDestination = if (preferences.isOnboardingCompleted) Route.DashboardScreen else Route.OnboardingScreen


    val navController = rememberNavController()

    NavHost (
        navController = navController,
        startDestination = Route.OnboardingScreen
    ) {

        composable<Route.OnboardingScreen>
        {
            OnboardingScreen(
                onFinish = {
                    preferences.isOnboardingCompleted = true
                    navController.navigate(Route.OnboardingScreen){
                        popUpTo(Route.DashboardScreen) {inclusive = true}
                    }
                }
            )
        }
        composable<Route.DashboardScreen>
        {
            DashboardScreen()
        }
        composable<Route.NoteScreen> {  }
        composable<Route.FindScreen> {  }
        composable<Route.ReportScreen> {  }
        composable<Route.ProjectScreen> {  }


    }
}