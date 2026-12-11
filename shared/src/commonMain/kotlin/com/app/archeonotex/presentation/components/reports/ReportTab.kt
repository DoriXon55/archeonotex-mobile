package com.app.archeonotex.presentation.components.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.project_details_empty_reports_description
import archeonotex.shared.generated.resources.project_details_empty_reports_title
import archeonotex.shared.generated.resources.report_status_failed
import archeonotex.shared.generated.resources.report_status_generating
import com.app.archeonotex.domain.model.ReportStatus
import com.app.archeonotex.presentation.components.AppIconTile
import com.app.archeonotex.presentation.components.EmptyState
import com.app.archeonotex.presentation.components.ListCard
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.NeutralOnSurfaceSubtle
import com.app.archeonotex.presentation.theme.tabularNumbers
import com.app.archeonotex.presentation.ui.items.ReportUiItem
import org.jetbrains.compose.resources.stringResource

@Composable
fun ReportTab(
    reports: List<ReportUiItem>,
    onReportClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing

    if (reports.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth()) {
            EmptyState(
                icon = Icons.Outlined.Description,
                title = stringResource(Res.string.project_details_empty_reports_title),
                description = stringResource(Res.string.project_details_empty_reports_description),
                modifier = Modifier.padding(horizontal = spacing.screenHorizontal, vertical = spacing.large)
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = spacing.screenHorizontal,
            end = spacing.screenHorizontal,
            top = spacing.large,
            bottom = spacing.large
        )
    ) {
        item(key = "reports") {
            ListCard(
                items = reports,
                itemKey = { it.id.toString() }
            ) { report ->
                ReportRow(report = report, onClick = { onReportClick(report.id.toString()) })
            }
        }
    }
}

@Composable
private fun ReportRow(report: ReportUiItem, onClick: () -> Unit) {
    val spacing = AppTheme.spacing
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = spacing.large, top = spacing.medium, bottom = spacing.medium, end = spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (report.status) {
            ReportStatus.DRAFT -> Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(spacing.iconButton),
                    strokeWidth = 2.dp
                )
            }
            ReportStatus.FAILED -> AppIconTile(
                icon = Icons.Outlined.ErrorOutline,
                container = colors.errorContainer,
                tint = colors.error
            )
            ReportStatus.GENERATED -> AppIconTile(icon = Icons.Outlined.Description)
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = report.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = report.formattedDate,
                style = MaterialTheme.typography.bodyMedium.tabularNumbers,
                color = colors.onSurfaceVariant
            )
            when (report.status) {
                ReportStatus.DRAFT -> Text(
                    text = stringResource(Res.string.report_status_generating),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                ReportStatus.FAILED -> Text(
                    text = stringResource(Res.string.report_status_failed),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.error
                )
                ReportStatus.GENERATED -> Unit
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = NeutralOnSurfaceSubtle,
            modifier = Modifier.size(spacing.iconMedium)
        )
    }
}