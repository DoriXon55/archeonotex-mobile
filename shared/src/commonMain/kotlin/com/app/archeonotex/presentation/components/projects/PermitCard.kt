package com.app.archeonotex.presentation.components.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.project_details_permit_issued
import archeonotex.shared.generated.resources.project_details_permit_title
import archeonotex.shared.generated.resources.project_details_permit_valid_until
import archeonotex.shared.generated.resources.project_details_report_deadline
import com.app.archeonotex.presentation.components.AppCard
import com.app.archeonotex.presentation.components.AppIconTile
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.NeutralOnSurfaceSubtle
import com.app.archeonotex.presentation.theme.tabularNumbers
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PermitCard(
    permitNumber: String?,
    issuedAt: String?,
    validUntil: String?,
    reportDeadline: String?,
    modifier: Modifier = Modifier
) {
    val spacing = AppTheme.spacing
    val hasRows = issuedAt != null || validUntil != null || reportDeadline != null

    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconTile(icon = Icons.Outlined.Description)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(Res.string.project_details_permit_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = NeutralOnSurfaceSubtle
                    )
                    if (permitNumber != null) {
                        Text(
                            text = permitNumber,
                            style = MaterialTheme.typography.titleMedium.tabularNumbers,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (hasRows) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
            if (issuedAt != null) PermitRow(Res.string.project_details_permit_issued, issuedAt)
            if (validUntil != null) PermitRow(Res.string.project_details_permit_valid_until, validUntil)
            if (reportDeadline != null) {
                PermitRow(Res.string.project_details_report_deadline, reportDeadline, emphasized = true)
            }
        }
    }
}

@Composable
private fun PermitRow(
    label: StringResource,
    value: String,
    emphasized: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.tabularNumbers.copy(
                fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}