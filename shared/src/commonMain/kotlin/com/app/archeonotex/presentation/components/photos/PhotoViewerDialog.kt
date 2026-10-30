package com.app.archeonotex.presentation.components.photos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_cancel
import archeonotex.shared.generated.resources.common_delete
import archeonotex.shared.generated.resources.photo_delete_message
import archeonotex.shared.generated.resources.photo_delete_title
import archeonotex.shared.generated.resources.photo_description
import archeonotex.shared.generated.resources.photo_not_on_phone
import archeonotex.shared.generated.resources.photo_viewer_close
import com.app.archeonotex.domain.photo.PhotoStorage
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.PhotoUiItem
import org.jetbrains.compose.resources.stringResource


@Composable
fun PhotoViewerDialog(
    photo: PhotoUiItem,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val spacing = AppTheme.spacing

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            if (photo.localPath != null) {
                PhotoImage(
                    path = photo.localPath,
                    isOnDrive = photo.isOnDrive,
                    contentDescription = stringResource(Res.string.photo_description),
                    maxPx = PhotoStorage.MAX_PHOTO_PX,
                    contentScale = ContentScale.Fit,
                    placeholderBackground = Color.Black,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = stringResource(Res.string.photo_not_on_phone),
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(spacing.xxl),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().safeDrawingPadding().padding(spacing.small),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(Res.string.photo_viewer_close), tint = Color.White)
                }
                if (onDelete != null) {
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Outlined.Delete, contentDescription = stringResource(Res.string.common_delete), tint = Color.White)
                    }
                }
            }
        }
    }

    if (confirmDelete && onDelete != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(Res.string.photo_delete_title)) },
            text = { Text(stringResource(Res.string.photo_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) {
                    Text(text = stringResource(Res.string.common_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(Res.string.common_cancel)) }
            },
        )
    }
}