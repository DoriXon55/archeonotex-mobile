package com.app.archeonotex.presentation.ui.artifact

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.entry_site_label
import archeonotex.shared.generated.resources.artifact_details_delete_message
import archeonotex.shared.generated.resources.artifact_details_delete_title
import archeonotex.shared.generated.resources.artifact_details_location
import archeonotex.shared.generated.resources.artifact_details_no_details
import archeonotex.shared.generated.resources.artifact_details_not_found
import archeonotex.shared.generated.resources.common_back
import archeonotex.shared.generated.resources.common_cancel
import archeonotex.shared.generated.resources.common_delete
import archeonotex.shared.generated.resources.common_edit
import archeonotex.shared.generated.resources.create_artifact_field_condition
import archeonotex.shared.generated.resources.create_artifact_field_context
import archeonotex.shared.generated.resources.create_artifact_field_depth
import archeonotex.shared.generated.resources.create_artifact_field_dimensions
import archeonotex.shared.generated.resources.create_artifact_field_material
import archeonotex.shared.generated.resources.create_artifact_field_weight
import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.SyncStatus
import com.app.archeonotex.presentation.components.photos.PhotoGallerySection
import com.app.archeonotex.presentation.components.photos.PhotoViewerDialog
import com.app.archeonotex.presentation.theme.AppTheme
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Preview
@Composable
private fun ArtifactScreenPreview() {
    val now = Clock.System.now()
    AppTheme {
        ArtifactScreen(
            state = ArtifactState(
                isLoading = false,
                artifact = Artifact(
                    id = Uuid.random(),
                    siteId = Uuid.random(),
                    userId = Uuid.random(),
                    artifactNumber = "A-001",
                    name = "Fragment naczynia",
                    material = "ceramika",
                    dimensions = "6 × 5 cm",
                    weight = 42.0,
                    conditionState = "dobry",
                    context = "warstwa II, obiekt 3",
                    depth = 45.5,
                    latitude = 52.787,
                    longitude = 17.738,
                    version = 0,
                    recordedAt = now,
                    createdAt = now,
                    updatedAt = now,
                    syncStatus = SyncStatus.PENDING,
                    deletedAt = null,
                ),
            ),
            onAction = {},
            onEditClick = {},
            onNavigateBack = {},
        )
    }
}

@Composable
fun ArtifactScreen(
    state: ArtifactState,
    onAction: (ArtifactAction) -> Unit,
    onEditClick: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    val artifact = state.artifact
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var previewPhotoId by rememberSaveable { mutableStateOf<String?>(null) }
    val actionsEnabled = artifact != null && !state.isDeleting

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
                    IconButton(onClick = onEditClick, enabled = actionsEnabled) {
                        Icon(Icons.Outlined.Edit, contentDescription = stringResource(Res.string.common_edit))
                    }
                    IconButton(onClick = { showDeleteDialog = true }, enabled = actionsEnabled) {
                        Icon(Icons.Outlined.Delete, contentDescription = stringResource(Res.string.common_delete))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
            )
        },
    ) { innerPadding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            artifact == null -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.artifact_details_not_found),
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
                ArtifactHeader(
                    title = artifact.name,
                    subtitle = listOfNotNull(
                        artifact.artifactNumber,
                        artifact.recordedAt.toDisplayDateTime(),
                        state.siteLabel?.let { stringResource(Res.string.entry_site_label, it) },
                    ).joinToString(" · "),
                )

                val details = artifact.detailRows()
                ArtifactSection {
                    if (details.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.artifact_details_no_details),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        details.forEach { (label, value) -> DetailRow(label = stringResource(label), value = value) }
                    }
                }

                PhotoGallerySection(photos = state.photos, onPhotoClick = { previewPhotoId = it })

                val latitude = artifact.latitude
                val longitude = artifact.longitude
                if (latitude != null && longitude != null) {
                    ArtifactSection {
                        DetailRow(
                            label = stringResource(Res.string.artifact_details_location),
                            value = "${latitude.toCoordinate('N', 'S')}, ${longitude.toCoordinate('E', 'W')}",
                        )
                    }
                }
            }
        }
    }

    state.photos.firstOrNull { it.id == previewPhotoId }?.let { photo ->
        PhotoViewerDialog(
            photo = photo,
            onDismiss = { previewPhotoId = null },
            onDelete = {
                previewPhotoId = null
                onAction(ArtifactAction.OnDeletePhotoConfirm(photo.id))
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.artifact_details_delete_title)) },
            text = { Text(stringResource(Res.string.artifact_details_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onAction(ArtifactAction.OnDeleteConfirm)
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

private fun Artifact.detailRows(): List<Pair<StringResource, String>> = buildList {
    material?.takeIf { it.isNotBlank() }?.let { add(Res.string.create_artifact_field_material to it) }
    dimensions?.takeIf { it.isNotBlank() }?.let { add(Res.string.create_artifact_field_dimensions to it) }
    weight?.let { add(Res.string.create_artifact_field_weight to it.toDisplayNumber()) }
    depth?.let { add(Res.string.create_artifact_field_depth to it.toDisplayNumber()) }
    conditionState?.takeIf { it.isNotBlank() }?.let { add(Res.string.create_artifact_field_condition to it) }
    context?.takeIf { it.isNotBlank() }?.let { add(Res.string.create_artifact_field_context to it) }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ArtifactHeader(title: String, subtitle: String) {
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
private fun ArtifactSection(content: @Composable ColumnScope.() -> Unit) {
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

private fun Double.toDisplayNumber(): String =
    if (this % 1.0 == 0.0 && abs(this) < 1e15) toLong().toString() else toString()

private fun Instant.toDisplayDateTime(): String {
    val local = toLocalDateTime(TimeZone.currentSystemDefault())
    val parts = local.date.toString().split('-')
    val date = if (parts.size == 3) "${parts[2]}.${parts[1]}.${parts[0]}" else local.date.toString()
    val time = "${local.hour.toString().padStart(2, '0')}:${local.minute.toString().padStart(2, '0')}"
    return "$date, $time"
}

private fun Double.toCoordinate(positive: Char, negative: Char): String {
    val scaled = (abs(this) * 100_000).roundToLong()
    val fraction = (scaled % 100_000).toString().padStart(5, '0')
    return "${scaled / 100_000}.$fraction° ${if (this >= 0) positive else negative}"
}