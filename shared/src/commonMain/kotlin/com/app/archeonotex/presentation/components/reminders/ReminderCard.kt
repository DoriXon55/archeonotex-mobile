package com.app.archeonotex.presentation.components.reminders

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.reminder_overdue
import archeonotex.shared.generated.resources.reminder_type_custom
import archeonotex.shared.generated.resources.reminder_type_permit_expiry
import archeonotex.shared.generated.resources.reminder_type_report_deadline
import com.app.archeonotex.domain.model.ReminderType
import com.app.archeonotex.presentation.components.AppCard
import com.app.archeonotex.presentation.components.AppIconTile
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.tabularNumbers
import com.app.archeonotex.presentation.ui.items.ReminderUiItem
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

private const val DISMISS_DELAY_MS = 700L

private const val RESET_AFTER_FAILURE_MS = 2_000L

@Composable
fun ReminderRow(
    reminderUiItem: ReminderUiItem,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    var isChecked by remember(reminderUiItem.id) { mutableStateOf(false) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(isChecked) {
        if (!isChecked) return@LaunchedEffect
        delay(DISMISS_DELAY_MS.milliseconds)
        currentOnDismiss()
        delay(RESET_AFTER_FAILURE_MS.milliseconds)
        isChecked = false
    }

    val colors = MaterialTheme.colorScheme
    val spacing = AppTheme.spacing
    val isOverdue = reminderUiItem.isOverdue && !isChecked
    val typeName = reminderUiItem.type.displayName()

    val badgeContainer by animateColorAsState(
        targetValue = if (isOverdue) colors.errorContainer else colors.surfaceVariant,
        label = "reminderBadgeContainer"
    )
    val badgeTint by animateColorAsState(
        targetValue = if (isOverdue) colors.error else colors.onSurfaceVariant,
        label = "reminderBadgeTint"
    )
    val dateColor = if (isOverdue) colors.error else colors.onSurfaceVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(
                start = spacing.large,
                top = spacing.medium,
                bottom = spacing.medium,
                end = spacing.extraSmall
            ),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconTile(
            icon = reminderUiItem.type.icon(),
            contentDescription = typeName,
            container = badgeContainer,
            tint = badgeTint,
            shape = CircleShape
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = reminderUiItem.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isChecked) colors.onSurfaceVariant else colors.onSurface,
                textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isOverdue) Icons.Outlined.WarningAmber else Icons.Outlined.Event,
                    contentDescription = null,
                    tint = dateColor,
                    modifier = Modifier.size(spacing.iconSmall)
                )
                Text(
                    text = if (isOverdue) {
                        "${reminderUiItem.dateText} · ${stringResource(Res.string.reminder_overdue)}"
                    } else {
                        reminderUiItem.dateText
                    },
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers.copy(
                        fontWeight = if (isOverdue) FontWeight.Medium else FontWeight.Normal
                    ),
                    color = dateColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Checkbox(
            checked = isChecked,
            onCheckedChange = { isChecked = it },
            modifier = Modifier.semantics { contentDescription = reminderUiItem.title }
        )
    }
}

@Composable
fun ReminderCard(
    reminderUiItem: ReminderUiItem,
    onDismiss: () -> Unit,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier) {
        ReminderRow(
            reminderUiItem = reminderUiItem,
            onDismiss = onDismiss,
            onClick = onClick
        )
    }
}

private fun ReminderType.icon(): ImageVector = when (this) {
    ReminderType.PERMIT_EXPIRY -> Icons.Outlined.Description
    ReminderType.REPORT_DEADLINE -> Icons.Outlined.EditNote
    ReminderType.CUSTOM -> Icons.Outlined.NotificationsNone
}

@Composable
private fun ReminderType.displayName(): String = stringResource(
    when (this) {
        ReminderType.PERMIT_EXPIRY -> Res.string.reminder_type_permit_expiry
        ReminderType.REPORT_DEADLINE -> Res.string.reminder_type_report_deadline
        ReminderType.CUSTOM -> Res.string.reminder_type_custom
    }
)