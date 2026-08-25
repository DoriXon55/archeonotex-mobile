package com.app.archeonotex.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController


import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.onboarding.OnboardingScreen



@Composable
fun AppNavigation()
{
    val preferences = AppPreferences()
    val startDestination = if (preferences.isOnboardingCompleted) Route.HomeScreen else Route.OnboardingScreen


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
                    navController.navigate(Route.HomeScreen){
                        popUpTo(Route.OnboardingScreen) {inclusive = true}
                    }
                }
            )
        }
        composable<Route.HomeScreen>
        {
            TODO()
        }
    }
}