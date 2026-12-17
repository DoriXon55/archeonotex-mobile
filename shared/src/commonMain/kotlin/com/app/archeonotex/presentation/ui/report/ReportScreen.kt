package com.app.archeonotex.presentation.ui.report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_back
import archeonotex.shared.generated.resources.common_cancel
import archeonotex.shared.generated.resources.common_delete
import archeonotex.shared.generated.resources.report_delete_message
import archeonotex.shared.generated.resources.report_delete_title
import archeonotex.shared.generated.resources.report_failed_message
import archeonotex.shared.generated.resources.report_generated_at
import archeonotex.shared.generated.resources.report_generating_message
import archeonotex.shared.generated.resources.report_hint
import archeonotex.shared.generated.resources.report_not_found
import archeonotex.shared.generated.resources.report_open
import archeonotex.shared.generated.resources.report_project_data
import archeonotex.shared.generated.resources.report_project_data_hint
import archeonotex.shared.generated.resources.report_share
import archeonotex.shared.generated.resources.report_stat_artifacts
import archeonotex.shared.generated.resources.report_stat_notes
import archeonotex.shared.generated.resources.report_stat_sites
import com.app.archeonotex.domain.model.Report
import com.app.archeonotex.domain.model.ReportStatus
import com.app.archeonotex.presentation.components.AppCard
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.AppSecondaryButton
import com.app.archeonotex.presentation.components.ListSectionHeader
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.tabularNumbers
import com.app.archeonotex.presentation.ui.items.toReportDateText
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.uuid.Uuid

@Preview
@Composable
private fun ReportScreenPreview() {
    val now = Clock.System.now()
    AppTheme {
        ReportScreen(
            state = ReportState(
                isLoading = false,
                report = Report(
                    id = Uuid.random(),
                    projectId = Uuid.random(),
                    userId = Uuid.random(),
                    title = "Sprawozdanie – Wykopaliska Biskupin",
                    localPath = "/data/reports/1/Sprawozdanie.docx",
                    status = ReportStatus.GENERATED,
                    generatedAt = now,
                    createdAt = now,
                    updatedAt = now,
                ),
                siteCount = 3,
                noteCount = 21,
                artifactCount = 11,
            ),
            onAction = {},
            onNavigateBack = {},
        )
    }
}

@Composable
fun ReportScreen(
    state: ReportState,
    onAction: (ReportAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    val report = state.report
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }, enabled = report != null && !state.isDeleting) {
                        Icon(Icons.Outlined.Delete, contentDescription = stringResource(Res.string.common_delete))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                ),
            )
        },
    ) { innerPadding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            report == null -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.report_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(spacing.large),
                )
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.screenHorizontal)
                    .padding(bottom = spacing.xxl),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                ReportHeader(
                    title = report.title,
                    subtitle = stringResource(
                        Res.string.report_generated_at,
                        (report.generatedAt ?: report.createdAt).toReportDateText()
                    ),
                )

                val siteCount = state.siteCount
                val noteCount = state.noteCount
                val artifactCount = state.artifactCount
                if (siteCount != null && noteCount != null && artifactCount != null) {
                    ReportStats(
                        siteCount = siteCount,
                        noteCount = noteCount,
                        artifactCount = artifactCount,
                    )
                }

                when (report.status) {
                    ReportStatus.GENERATED -> {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                            AppPrimaryButton(
                                text = stringResource(Res.string.report_open),
                                onClick = { onAction(ReportAction.OnOpenClick) },
                                enabled = !state.isDeleting,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            AppSecondaryButton(
                                text = stringResource(Res.string.report_share),
                                icon = Icons.Outlined.Share,
                                onClick = { onAction(ReportAction.OnShareClick) },
                                enabled = !state.isDeleting,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        ReportNote(
                            icon = Icons.Outlined.Info,
                            text = stringResource(Res.string.report_hint),
                        )
                    }

                    ReportStatus.DRAFT -> ReportNote(
                        icon = null,
                        text = stringResource(Res.string.report_generating_message),
                        showProgress = true,
                    )

                    ReportStatus.FAILED -> ReportNote(
                        icon = Icons.Outlined.ErrorOutline,
                        text = stringResource(Res.string.report_failed_message),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.report_delete_title)) },
            text = { Text(stringResource(Res.string.report_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onAction(ReportAction.OnDeleteConfirm)
                }) {
                    Text(text = stringResource(Res.string.common_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(Res.string.common_cancel))
                }
            },
        )
    }
}

@Composable
private fun ReportHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.extraSmall)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.tabularNumbers,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ReportNote(
    icon: ImageVector?,
    text: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    showProgress: Boolean = false,
) {
    val spacing = AppTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(spacing.cardContentPadding),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        verticalAlignment = Alignment.Top,
    ) {
        if (showProgress) {
            CircularProgressIndicator(
                modifier = Modifier.size(spacing.iconButton),
                strokeWidth = 2.dp,
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(spacing.iconButton),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (tint == MaterialTheme.colorScheme.error) tint else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ReportStats(siteCount: Int, noteCount: Int, artifactCount: Int) {
    val spacing = AppTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
        ListSectionHeader(title = stringResource(Res.string.report_project_data))
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
            ReportStatTile(count = siteCount, label = Res.plurals.report_stat_sites, modifier = Modifier.weight(1f))
            ReportStatTile(count = noteCount, label = Res.plurals.report_stat_notes, modifier = Modifier.weight(1f))
            ReportStatTile(count = artifactCount, label = Res.plurals.report_stat_artifacts, modifier = Modifier.weight(1f))
        }
        Text(
            text = stringResource(Res.string.report_project_data_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ReportStatTile(count: Int, label: PluralStringResource, modifier: Modifier = Modifier) {
    val spacing = AppTheme.spacing
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .semantics(mergeDescendants = true) { }
                .padding(horizontal = spacing.medium, vertical = spacing.medium),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge.tabularNumbers,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = pluralStringResource(label, count),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}