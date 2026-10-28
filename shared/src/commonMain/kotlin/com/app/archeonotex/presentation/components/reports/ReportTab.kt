package com.app.archeonotex.presentation.components.reports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.project_details_empty_reports_description
import archeonotex.shared.generated.resources.project_details_empty_reports_title
import archeonotex.shared.generated.resources.report_status_failed
import archeonotex.shared.generated.resources.report_status_generating
import com.app.archeonotex.domain.model.ReportStatus
import com.app.archeonotex.presentation.theme.AppTheme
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
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.padding(horizontal = spacing.screenHorizontal),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(spacing.giant),
                )
                Text(
                    text = stringResource(Res.string.project_details_empty_reports_title),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.project_details_empty_reports_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = spacing.screenHorizontal,
            end = spacing.screenHorizontal,
            top = spacing.medium,
            bottom = spacing.giant + spacing.giant,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        items(reports, key = { it.id.toString() }) { report ->
            ReportRow(report = report, onClick = { onReportClick(report.id.toString()) })
        }
    }
}

@Composable
private fun ReportRow(report: ReportUiItem, onClick: () -> Unit) {
    val spacing = AppTheme.spacing
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            if (report.status == ReportStatus.DRAFT) {
                CircularProgressIndicator(modifier = Modifier.size(spacing.iconMedium), strokeWidth = 2.dp)
            } else {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = if (report.status == ReportStatus.FAILED) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(spacing.iconMedium),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                Text(
                    text = report.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = report.formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                when (report.status) {
                    ReportStatus.DRAFT -> Text(
                        text = stringResource(Res.string.report_status_generating),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ReportStatus.FAILED -> Text(
                        text = stringResource(Res.string.report_status_failed),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                    ReportStatus.GENERATED -> Unit
                }
            }
        }
    }
}