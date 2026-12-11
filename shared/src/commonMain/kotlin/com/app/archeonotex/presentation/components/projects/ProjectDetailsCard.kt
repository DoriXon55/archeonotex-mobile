package com.app.archeonotex.presentation.components.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.tabularNumbers
import com.app.archeonotex.presentation.util.formatCoordinates

@Composable
fun ProjectDetailsCard(
    title: String,
    latitude: Double?,
    longitude: Double?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val details = listOfNotNull(
        subtitle?.takeIf { it.isNotBlank() },
        if (latitude != null && longitude != null) formatCoordinates(latitude, longitude) else null
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.extraSmall)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        if (details.isNotEmpty()) {
            Text(
                text = details.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium.tabularNumbers,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}