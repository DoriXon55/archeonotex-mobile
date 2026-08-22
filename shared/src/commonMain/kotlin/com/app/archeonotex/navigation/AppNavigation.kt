package com.app.archeonotex.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController


import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.archeonotex.onboarding.OnboardingScreen
object Route {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Route.ONBOARDING
)
{
    NavHost (
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Route.ONBOARDING)
        {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(Route.HOME){
                        popUpTo(Route.ONBOARDING) {inclusive = true}
                    }
                }
            )
        }
        composable(Route.HOME)
        {
            TODO()
        }
    }
}