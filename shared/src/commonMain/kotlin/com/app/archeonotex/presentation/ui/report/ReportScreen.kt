package com.app.archeonotex.presentation.ui.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import archeonotex.shared.generated.resources.report_share
import com.app.archeonotex.domain.model.Report
import com.app.archeonotex.domain.model.ReportStatus
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.toReportDateText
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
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
                    .padding(horizontal = spacing.screenHorizontal, vertical = spacing.screenVertical),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                ReportHeader(
                    title = report.title,
                    subtitle = stringResource(Res.string.report_generated_at, (report.generatedAt ?: report.createdAt).toReportDateText()),
                )

                when (report.status) {
                    ReportStatus.GENERATED -> {
                        Button(
                            onClick = { onAction(ReportAction.OnOpenClick) },
                            enabled = !state.isDeleting,
                            modifier = Modifier.fillMaxWidth().height(spacing.buttonHeight),
                        ) {
                            Text(stringResource(Res.string.report_open))
                        }
                        OutlinedButton(
                            onClick = { onAction(ReportAction.OnShareClick) },
                            enabled = !state.isDeleting,
                            modifier = Modifier.fillMaxWidth().height(spacing.buttonHeight),
                        ) {
                            Text(stringResource(Res.string.report_share))
                        }
                        ReportSection {
                            Text(
                                text = stringResource(Res.string.report_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    ReportStatus.DRAFT -> ReportSection {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(spacing.iconMedium), strokeWidth = 2.dp)
                            Text(
                                text = stringResource(Res.string.report_generating_message),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    ReportStatus.FAILED -> ReportSection {
                        Text(
                            text = stringResource(Res.string.report_failed_message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppTheme.spacing.extraLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ReportSection(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
            content = content,
        )
    }
}