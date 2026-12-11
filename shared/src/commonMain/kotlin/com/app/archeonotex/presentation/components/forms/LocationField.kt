package com.app.archeonotex.presentation.components.forms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.create_note_add_location
import archeonotex.shared.generated.resources.create_note_remove_location
import com.app.archeonotex.domain.model.GeoPoint
import com.app.archeonotex.presentation.components.AppCard
import com.app.archeonotex.presentation.components.AppIconTile
import com.app.archeonotex.presentation.components.AppSecondaryButton
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.tabularNumbers
import com.app.archeonotex.presentation.util.formatCoordinates
import org.jetbrains.compose.resources.stringResource

@Composable
fun LocationField(
    location: GeoPoint?,
    isLocating: Boolean,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = AppTheme.spacing

    if (location == null) {
        AppSecondaryButton(
            text = stringResource(Res.string.create_note_add_location),
            icon = Icons.Outlined.LocationOn,
            loading = isLocating,
            onClick = onAddClick,
            modifier = modifier.fillMaxWidth()
        )
    } else {
        AppCard(modifier = modifier) {
            Row(
                modifier = Modifier.padding(
                    start = spacing.cardContentPadding,
                    top = spacing.medium,
                    bottom = spacing.medium,
                    end = spacing.extraSmall
                ),
                horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconTile(icon = Icons.Outlined.LocationOn)
                Text(
                    text = formatCoordinates(location.latitude, location.longitude),
                    style = MaterialTheme.typography.bodyLarge.tabularNumbers,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRemoveClick) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(Res.string.create_note_remove_location),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun LocationFieldPreview() {
    AppTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            LocationField(location = null, isLocating = false, onAddClick = {}, onRemoveClick = {})
            LocationField(location = GeoPoint(52.787, 17.738, 95.0), isLocating = false, onAddClick = {}, onRemoveClick = {})
        }
    }
}