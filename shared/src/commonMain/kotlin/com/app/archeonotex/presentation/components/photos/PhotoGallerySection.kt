package com.app.archeonotex.presentation.components.photos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.photo_description
import archeonotex.shared.generated.resources.photos_count
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.PhotoUiItem
import org.jetbrains.compose.resources.stringResource

@Composable
fun PhotoGallerySection(
    photos: List<PhotoUiItem>,
    onPhotoClick: (photoId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (photos.isEmpty()) return
    val spacing = AppTheme.spacing
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            Text(
                text = stringResource(Res.string.photos_count, photos.size.toString()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                items(photos, key = { it.id }) { photo ->
                    PhotoImage(
                        path = photo.localPath,
                        isOnDrive = photo.isOnDrive,
                        contentDescription = stringResource(Res.string.photo_description),
                        modifier = Modifier
                            .size(120.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { onPhotoClick(photo.id) },
                    )
                }
            }
        }
    }
}