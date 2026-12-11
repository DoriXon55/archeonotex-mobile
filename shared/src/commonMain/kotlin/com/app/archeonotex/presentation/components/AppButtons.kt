package com.app.archeonotex.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.app.archeonotex.presentation.theme.AppTheme

@Composable
fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.medium,
        contentPadding = contentPadding(icon, loading),
        modifier = modifier.heightIn(min = AppTheme.spacing.buttonHeight)
    ) {
        ButtonContent(text = text, icon = icon, loading = loading)
    }
}

@Composable
fun AppSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loading: Boolean = false
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.medium,
        contentPadding = contentPadding(icon, loading),
        modifier = modifier.heightIn(min = AppTheme.spacing.buttonHeight)
    ) {
        ButtonContent(text = text, icon = icon, loading = loading)
    }
}

@Composable
fun AppDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loading: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val active = enabled && !loading

    OutlinedButton(
        onClick = onClick,
        enabled = active,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, if (active) colors.error.copy(alpha = 0.5f) else colors.onSurface.copy(alpha = 0.12f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
        contentPadding = contentPadding(icon, loading),
        modifier = modifier.heightIn(min = AppTheme.spacing.buttonHeight)
    ) {
        ButtonContent(text = text, icon = icon, loading = loading)
    }
}

@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.heightIn(min = AppTheme.spacing.touchTarget)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) color else Color.Unspecified
        )
    }
}

@Composable
private fun RowScope.ButtonContent(
    text: String,
    icon: ImageVector?,
    loading: Boolean
) {
    val spacing = AppTheme.spacing

    if (loading) {
        CircularProgressIndicator(
            modifier = Modifier.size(spacing.iconButton),
            strokeWidth = 2.dp,
            color = LocalContentColor.current
        )
        Spacer(Modifier.width(spacing.small))
    } else if (icon != null) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(spacing.iconButton)
        )
        Spacer(Modifier.width(spacing.small))
    }
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center
    )
}

private fun contentPadding(icon: ImageVector?, loading: Boolean): PaddingValues =
    if (icon != null || loading) ButtonDefaults.ButtonWithIconContentPadding else ButtonDefaults.ContentPadding