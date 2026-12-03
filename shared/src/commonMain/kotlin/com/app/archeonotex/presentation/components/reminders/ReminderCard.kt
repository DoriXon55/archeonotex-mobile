package com.app.archeonotex.presentation.components.reminders

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.ui.graphics.Color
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
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.ArtifactGoldDark
import com.app.archeonotex.presentation.ui.items.ReminderUiItem
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

private const val DISMISS_DELAY_MS = 700L

private const val RESET_AFTER_FAILURE_MS = 2_000L

private val BadgeSize = 40.dp

private const val BADGE_BACKGROUND_ALPHA = 0.12f

@Composable
fun ReminderCard(
    reminderUiItem: ReminderUiItem,
    onDismiss: () -> Unit,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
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

    val isOverdue = reminderUiItem.isOverdue && !isChecked
    val typeName = reminderUiItem.type.displayName()

    val badgeColor by animateColorAsState(
        targetValue = when {
            isChecked -> MaterialTheme.colorScheme.onSurfaceVariant
            isOverdue -> MaterialTheme.colorScheme.error
            else -> reminderUiItem.type.badgeColor()
        },
        label = "reminderBadgeColor"
    )
    val dateColor = if (isOverdue) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(
                    start = AppTheme.spacing.medium,
                    top = AppTheme.spacing.medium,
                    bottom = AppTheme.spacing.medium,
                    end = AppTheme.spacing.extraSmall
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(BadgeSize)
                    .background(badgeColor.copy(alpha = BADGE_BACKGROUND_ALPHA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = reminderUiItem.type.icon(),
                    contentDescription = typeName,
                    tint = badgeColor,
                    modifier = Modifier.size(AppTheme.spacing.iconMedium)
                )
            }

            Spacer(Modifier.width(AppTheme.spacing.medium))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminderUiItem.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isChecked) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isOverdue) Icons.Outlined.EventBusy else Icons.Outlined.Event,
                        contentDescription = null,
                        tint = dateColor,
                        modifier = Modifier.size(AppTheme.spacing.iconSmall)
                    )
                    Spacer(Modifier.width(AppTheme.spacing.extraSmall))
                    Text(
                        text = if (isOverdue) {
                            "${reminderUiItem.dateText} · ${stringResource(Res.string.reminder_overdue)}"
                        } else {
                            reminderUiItem.dateText
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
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
}

@Composable
private fun ReminderType.badgeColor(): Color = when (this) {
    ReminderType.PERMIT_EXPIRY -> MaterialTheme.colorScheme.primary
    ReminderType.REPORT_DEADLINE -> ArtifactGoldDark
    ReminderType.CUSTOM -> MaterialTheme.colorScheme.secondary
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