package com.app.archeonotex.presentation.ui.note.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.archeonotex.presentation.util.AppPermission
import com.app.archeonotex.presentation.util.rememberPhotoPicker
import com.app.archeonotex.presentation.util.rememberPermissionRequester
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun CreateNoteRootScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateNoteViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val requestLocationPermission = rememberPermissionRequester(AppPermission.FINE_LOCATION)
    {
        viewModel.onAction(CreateNoteAction.OnAddLocationClick)
    }
    val requestMicPermission = rememberPermissionRequester(AppPermission.RECORD_AUDIO)
    {
        viewModel.onAction(CreateNoteAction.OnMicClick)
    }



    val photoPicker = rememberPhotoPicker(
        onPicked = { viewModel.onAction(CreateNoteAction.OnPhotosPicked(it)) },
        onError = { viewModel.onAction(CreateNoteAction.OnPhotoPickFailed(it)) },
    )

    LaunchedEffect(Unit)
    {
        viewModel.events.collect {
                event -> when(event){
            CreateNoteEvent.Saved, CreateNoteEvent.Close -> onNavigateBack()
        }
        }
    }

    CreateNoteScreen(
        state = state,
        onAction = { action ->
            when (action) {
                CreateNoteAction.OnAddLocationClick -> requestLocationPermission()
                CreateNoteAction.OnMicClick -> requestMicPermission()
                CreateNoteAction.OnTakePhotoClick -> photoPicker.takePhoto()
                CreateNoteAction.OnPickPhotosClick -> photoPicker.pickFromGallery()
                else -> viewModel.onAction(action)
            }
        },
        onBackClick = onNavigateBack,
    )

}