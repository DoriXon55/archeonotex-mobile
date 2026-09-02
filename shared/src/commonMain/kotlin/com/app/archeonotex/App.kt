package com.app.archeonotex

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.app.archeonotex.navigation.AppNavigation

import com.app.archeonotex.presentation.ui.onboarding.OnboardingScreen
import com.app.archeonotex.presentation.theme.AppTheme

@Composable
fun App() {
    AppTheme {
        AppNavigation()
    }
}