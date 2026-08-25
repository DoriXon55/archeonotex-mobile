package com.app.archeonotex.navigation

import kotlinx.serialization.Serializable


sealed interface Route{
    @Serializable
    data object OnboardingScreen: Route

    @Serializable
    data object HomeScreen: Route

}