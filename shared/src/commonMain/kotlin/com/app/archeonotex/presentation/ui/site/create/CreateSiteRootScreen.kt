package com.app.archeonotex.presentation.ui.site.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.archeonotex.presentation.components.ObserveAsEvents
import com.app.archeonotex.presentation.util.AppPermission
import com.app.archeonotex.presentation.util.rememberPermissionRequester
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreateSiteRootScreen(
    onSiteCreated: (siteId: String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: CreateSiteViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val requestLocationPermission = rememberPermissionRequester(AppPermission.FINE_LOCATION) {
        viewModel.onAction(CreateSiteAction.OnAddLocationClick)
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is CreateSiteEvent.Created -> onSiteCreated(event.siteId)
            CreateSiteEvent.Saved, CreateSiteEvent.Close -> onNavigateBack()
        }
    }

    CreateSiteScreen(
        state = state,
        onAction = { action ->
            when (action) {
                CreateSiteAction.OnAddLocationClick -> requestLocationPermission()
                else -> viewModel.onAction(action)
            }
        },
        onBackClick = onNavigateBack,
    )
}