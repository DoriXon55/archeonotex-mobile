package com.app.archeonotex.presentation.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.toUiText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

interface SnackbarController{
    val events: Flow<UiEvent.ShowSnackbar>
    suspend fun send(event: UiEvent.ShowSnackbar)
}

class DefaultSnackbarController : SnackbarController{
    private val channel = Channel<UiEvent.ShowSnackbar>(Channel.BUFFERED)
    override val events: Flow<UiEvent.ShowSnackbar> = channel.receiveAsFlow()
    override suspend fun send(event: UiEvent.ShowSnackbar) = channel.send(event)
}

suspend fun SnackbarController.showError(error: DataError.Local) = send(
    UiEvent.ShowSnackbar(error.toUiText(), isError = true)
)

@Composable
fun rememberAppSnackbarHostState(snackbarController: SnackbarController): SnackbarHostState {
    val hostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ObserveAsEvents(snackbarController.events){
        event -> scope.launch {
            hostState.currentSnackbarData?.dismiss()
        hostState.showSnackbar(getString(event.message))
    }
    }
    return hostState
}