package com.app.archeonotex.presentation.ui.artifact

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.photo.PhotoStorage
import com.app.archeonotex.domain.photo.PhotoSyncRepository
import com.app.archeonotex.domain.repository.artifact.ArtifactPhotoRepository
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.site.SiteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import com.app.archeonotex.navigation.Route
import com.app.archeonotex.presentation.components.SnackbarController
import com.app.archeonotex.presentation.components.showError
import com.app.archeonotex.presentation.ui.items.toPhotoRef
import com.app.archeonotex.presentation.ui.items.toPhotoUiItem
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ArtifactEvent {
    data object Deleted : ArtifactEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class ArtifactViewModel(
    savedStateHandle: SavedStateHandle,
    private val artifactRepository: ArtifactRepository,
    private val siteRepository: SiteRepository,
    private val snackbar: SnackbarController,
    private val artifactPhotoRepository: ArtifactPhotoRepository,
    private val photoStorage: PhotoStorage,
    private val photoSync: PhotoSyncRepository,
) : ViewModel() {

    private val artifactId = savedStateHandle.toRoute<Route.ArtifactScreen>().artifactId

    private val isDeleting = MutableStateFlow(false)

    private val artifact = artifactRepository.getArtifactById(artifactId)

    private val siteLabel: Flow<String?> = artifact.flatMapLatest { entry ->
        if (entry == null) flowOf(null) else siteRepository.getSiteById(entry.siteId.toString()).map { it?.label }
    }

    private val downloadRequested = mutableSetOf<String>()

    private val photos = artifactPhotoRepository.getPhotosForArtifact(artifactId).onEach { list ->
        list.filter { it.driveFileId != null && downloadRequested.add(it.id.toString()) }.forEach { photo ->
            viewModelScope.launch { photoSync.ensureLocal(photo.toPhotoRef()) }
        }
    }

    val state: StateFlow<ArtifactState> = combine(artifact, siteLabel, photos, isDeleting) { artifact, siteLabel, photos, deleting ->
        ArtifactState(isLoading = false, artifact = artifact, siteLabel = siteLabel, isDeleting = deleting, photos = photos.map { it.toPhotoUiItem() })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ArtifactState(isLoading = true),
    )

    private val _events = Channel<ArtifactEvent>(Channel.BUFFERED)
    val events: Flow<ArtifactEvent> = _events.receiveAsFlow()

    fun onAction(action: ArtifactAction) {
        when (action) {
            ArtifactAction.OnDeleteConfirm -> delete()
            is ArtifactAction.OnDeletePhotoConfirm -> deletePhoto(action.photoId)
        }
    }

    private fun deletePhoto(photoId: String) {
        val path = state.value.photos.firstOrNull { it.id == photoId }?.localPath
        viewModelScope.launch {
            when (val result = artifactPhotoRepository.deleteArtifactPhoto(photoId)) {
                is Result.Success -> path?.let { photoStorage.delete(listOf(it)) }
                is Result.Error -> snackbar.showError(result.error)
            }
        }
    }

    private fun delete() {
        if (isDeleting.value) return
        isDeleting.update { true }
        viewModelScope.launch {
            when (val result = artifactRepository.deleteArtifact(artifactId)) {
                is Result.Success -> _events.send(ArtifactEvent.Deleted)
                is Result.Error -> {
                    isDeleting.update { false }
                    snackbar.showError(result.error)
                }
            }
        }
    }
}