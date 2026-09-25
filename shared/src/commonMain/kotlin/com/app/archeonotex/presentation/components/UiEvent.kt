package com.app.archeonotex.presentation.components

import com.app.archeonotex.navigation.Route
import org.jetbrains.compose.resources.StringResource

sealed interface UiEvent {
    data class ShowSnackbar(val message: StringResource, val isError: Boolean = false) : UiEvent
    data class Navigate(val route: Route) : UiEvent
}