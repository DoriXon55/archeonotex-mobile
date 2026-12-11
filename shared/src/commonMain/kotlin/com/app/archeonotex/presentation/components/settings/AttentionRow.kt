package com.app.archeonotex.presentation.components.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.tabularNumbers

@Composable
fun AttentionRow(
    label: String,
    count: Int,
    hint: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = color,
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelLarge.tabularNumbers.copy(fontWeight = FontWeight.SemiBold),
                color = color,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.10f))
                    .padding(horizontal = spacing.medium, vertical = spacing.extraSmall)
            )
        }
        Text(
            text = hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}