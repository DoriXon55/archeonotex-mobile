package com.app.archeonotex.presentation.components.photos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.photos_form_hint
import archeonotex.shared.generated.resources.photos_pick
import archeonotex.shared.generated.resources.photos_remove
import archeonotex.shared.generated.resources.photos_section_title
import archeonotex.shared.generated.resources.photos_take
import archeonotex.shared.generated.resources.photo_description
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.PhotoUiItem
import org.jetbrains.compose.resources.stringResource


@Composable
fun PhotoFormSection(
    photos: List<PhotoUiItem>,
    isAdding: Boolean,
    onTakePhoto: () -> Unit,
    onPickPhotos: () -> Unit,
    onRemovePhoto: (photoId: String) -> Unit,
    onPhotoClick: (photoId: String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val spacing = AppTheme.spacing
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.small)) {
        Text(
            text = stringResource(Res.string.photos_section_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (photos.isNotEmpty() || isAdding) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                items(photos, key = { it.id }) { photo ->
                    Box(modifier = Modifier.size(THUMB_SIZE)) {
                        PhotoImage(
                            path = photo.localPath,
                            isOnDrive = photo.isOnDrive,
                            contentDescription = stringResource(Res.string.photo_description),
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onPhotoClick(photo.id) },
                        )
                        IconButton(
                            onClick = { onRemovePhoto(photo.id) },
                            enabled = enabled,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(spacing.extraSmall)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(Res.string.photos_remove),
                                modifier = Modifier.size(spacing.iconSmall),
                            )
                        }
                    }
                }
                if (isAdding) {
                    item(key = "adding") {
                        Box(
                            modifier = Modifier
                                .size(THUMB_SIZE)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) { CircularProgressIndicator(modifier = Modifier.size(spacing.iconLarge)) }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
            OutlinedButton(onClick = onTakePhoto, enabled = enabled, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(spacing.iconSmall))
                Spacer(Modifier.width(spacing.small))
                Text(stringResource(Res.string.photos_take))
            }
            OutlinedButton(onClick = onPickPhotos, enabled = enabled, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(spacing.iconSmall))
                Spacer(Modifier.width(spacing.small))
                Text(stringResource(Res.string.photos_pick))
            }
        }

        if (photos.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.photos_form_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val THUMB_SIZE = 96.dp