package com.app.archeonotex.presentation.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.entry_site_label
import archeonotex.shared.generated.resources.onboarding_preview_account_later
import archeonotex.shared.generated.resources.onboarding_preview_account_later_detail
import archeonotex.shared.generated.resources.onboarding_preview_changes_waiting
import archeonotex.shared.generated.resources.onboarding_preview_deadlines_label
import archeonotex.shared.generated.resources.onboarding_preview_no_account
import archeonotex.shared.generated.resources.onboarding_preview_no_account_detail
import archeonotex.shared.generated.resources.onboarding_preview_no_signal
import archeonotex.shared.generated.resources.onboarding_preview_note_saved
import archeonotex.shared.generated.resources.onboarding_preview_note_saved_where
import archeonotex.shared.generated.resources.onboarding_preview_note_title
import archeonotex.shared.generated.resources.onboarding_preview_permit_overdue
import archeonotex.shared.generated.resources.onboarding_preview_report_detail
import archeonotex.shared.generated.resources.onboarding_preview_report_due
import archeonotex.shared.generated.resources.onboarding_preview_report_title
import archeonotex.shared.generated.resources.onboarding_preview_site_name
import archeonotex.shared.generated.resources.reminder_type_permit_expiry
import archeonotex.shared.generated.resources.reminder_type_report_deadline
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.NeutralOnSurfaceSubtle
import com.app.archeonotex.presentation.theme.SemanticSuccess
import com.app.archeonotex.presentation.theme.SemanticSuccessLight
import com.app.archeonotex.presentation.theme.tabularNumbers
import org.jetbrains.compose.resources.stringResource

private const val SampleCoordinates = "52.7911, 17.7434"

@Composable
internal fun OnboardingPreviewContent(preview: OnboardingPreview) {
    when (preview) {
        OnboardingPreview.Deadlines -> DeadlinesPreview()
        OnboardingPreview.Offline -> OfflinePreview()
        OnboardingPreview.FieldData -> FieldDataPreview()
        OnboardingPreview.Ready -> ReadyPreview()
    }
}

@Composable
private fun DeadlinesPreview() {
    val colors = MaterialTheme.colorScheme

    PreviewText(
        text = stringResource(Res.string.onboarding_preview_deadlines_label),
        style = MaterialTheme.typography.bodySmall,
        color = NeutralOnSurfaceSubtle
    )
    PreviewCard {
        PreviewRow(
            icon = Icons.Outlined.CalendarToday,
            iconShape = CircleShape,
            title = stringResource(Res.string.reminder_type_report_deadline),
            detail = stringResource(Res.string.onboarding_preview_report_due)
        )
        PreviewDivider()
        PreviewRow(
            icon = Icons.Outlined.Description,
            iconShape = CircleShape,
            iconContainer = colors.errorContainer,
            iconTint = colors.error,
            title = stringResource(Res.string.reminder_type_permit_expiry),
            detail = stringResource(Res.string.onboarding_preview_permit_overdue),
            detailColor = colors.error,
            detailIcon = Icons.Outlined.WarningAmber
        )
    }
}

@Composable
private fun OfflinePreview() {
    val colors = MaterialTheme.colorScheme
    val spacing = AppTheme.spacing

    Surface(
        shape = CircleShape,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.medium, vertical = spacing.small),
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(spacing.iconSmall)
            )
            PreviewText(
                text = stringResource(Res.string.onboarding_preview_no_signal),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant
            )
        }
    }
    PreviewCard {
        PreviewRow(
            icon = Icons.Filled.Check,
            iconShape = CircleShape,
            iconContainer = SemanticSuccessLight,
            iconTint = SemanticSuccess,
            title = stringResource(Res.string.onboarding_preview_note_saved),
            detail = stringResource(Res.string.onboarding_preview_note_saved_where),
            verticalPadding = spacing.large
        )
        PreviewDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.large, vertical = spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudUpload,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(spacing.iconButton)
            )
            PreviewText(
                text = stringResource(Res.string.onboarding_preview_changes_waiting),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FieldDataPreview() {
    val colors = MaterialTheme.colorScheme
    val spacing = AppTheme.spacing

    PreviewCard {
        Column(
            modifier = Modifier.padding(spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)
        ) {
            PreviewText(
                text = stringResource(
                    Res.string.entry_site_label,
                    stringResource(Res.string.onboarding_preview_site_name)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = NeutralOnSurfaceSubtle
            )
            PreviewText(
                text = stringResource(Res.string.onboarding_preview_note_title),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )
            Row(
                modifier = Modifier.padding(top = spacing.extraSmall),
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Place,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(spacing.iconSmall)
                )
                PreviewText(
                    text = SampleCoordinates,
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
    PreviewCard {
        PreviewRow(
            icon = Icons.Outlined.Description,
            title = stringResource(Res.string.onboarding_preview_report_title),
            detail = stringResource(Res.string.onboarding_preview_report_detail)
        )
    }
}

@Composable
private fun ReadyPreview() {
    val spacing = AppTheme.spacing

    PreviewCard {
        PreviewRow(
            icon = Icons.Outlined.PhoneAndroid,
            title = stringResource(Res.string.onboarding_preview_no_account),
            detail = stringResource(Res.string.onboarding_preview_no_account_detail),
            verticalPadding = spacing.large
        )
        PreviewDivider()
        PreviewRow(
            icon = Icons.Outlined.Sync,
            title = stringResource(Res.string.onboarding_preview_account_later),
            detail = stringResource(Res.string.onboarding_preview_account_later_detail),
            verticalPadding = spacing.large
        )
    }
}

@Composable
internal fun IconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surfaceVariant,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shape: Shape = MaterialTheme.shapes.medium,
    tileSize: Dp = 40.dp,
    iconSize: Dp = AppTheme.spacing.iconButton
) {
    Box(
        modifier = modifier
            .size(tileSize)
            .clip(shape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun PreviewCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(content = content)
    }
}

@Composable
private fun PreviewDivider() {
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun PreviewRow(
    icon: ImageVector,
    title: String,
    detail: String,
    iconShape: Shape = MaterialTheme.shapes.medium,
    iconContainer: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    detailColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    detailIcon: ImageVector? = null,
    verticalPadding: Dp = AppTheme.spacing.medium
) {
    val spacing = AppTheme.spacing
    val detailStyle = MaterialTheme.typography.bodyMedium.tabularNumbers.let { style ->
        if (detailIcon != null) style.copy(fontWeight = FontWeight.Medium) else style
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.large, vertical = verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(icon = icon, container = iconContainer, tint = iconTint, shape = iconShape)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            PreviewText(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (detailIcon != null) {
                    Icon(
                        imageVector = detailIcon,
                        contentDescription = null,
                        tint = detailColor,
                        modifier = Modifier.size(spacing.iconSmall)
                    )
                }
                PreviewText(text = detail, style = detailStyle, color = detailColor)
            }
        }
    }
}

@Composable
private fun PreviewText(text: String, style: TextStyle, color: Color) {
    Text(
        text = text,
        style = style,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}