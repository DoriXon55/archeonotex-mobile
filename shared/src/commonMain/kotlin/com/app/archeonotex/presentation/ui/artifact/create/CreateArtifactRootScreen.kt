package com.app.archeonotex.presentation.ui.artifact.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.archeonotex.presentation.util.AppPermission
import com.app.archeonotex.presentation.util.rememberPhotoPicker
import com.app.archeonotex.presentation.util.rememberPermissionRequester
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreateArtifactRootScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateArtifactViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val requestLocationPermission = rememberPermissionRequester(AppPermission.FINE_LOCATION) {
        viewModel.onAction(CreateArtifactAction.OnAddLocationClick)
    }
    val requestMicPermission = rememberPermissionRequester(AppPermission.RECORD_AUDIO) {
        viewModel.onAction(CreateArtifactAction.OnMicClick)
    }

    val photoPicker = rememberPhotoPicker(
        onPicked = { viewModel.onAction(CreateArtifactAction.OnPhotosPicked(it)) },
        onError = { viewModel.onAction(CreateArtifactAction.OnPhotoPickFailed(it)) },
    )

    LaunchedEffect(Unit)
    {
        viewModel.events.collect {
                event -> when(event){
            CreateArtifactEvent.Saved, CreateArtifactEvent.Close -> onNavigateBack()
        }
        }
    }

    CreateArtifactScreen(
        state = state,
        onAction = { action ->
            when (action) {
                CreateArtifactAction.OnAddLocationClick -> requestLocationPermission()
                CreateArtifactAction.OnMicClick -> requestMicPermission()
                CreateArtifactAction.OnTakePhotoClick -> photoPicker.takePhoto()
                CreateArtifactAction.OnPickPhotosClick -> photoPicker.pickFromGallery()
                else -> viewModel.onAction(action)
            }
        },
        onBackClick = onNavigateBack,
    )

}