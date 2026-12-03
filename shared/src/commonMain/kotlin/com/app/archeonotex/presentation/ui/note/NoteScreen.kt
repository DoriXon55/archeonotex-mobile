package com.app.archeonotex.presentation.ui.note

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
import archeonotex.shared.generated.resources.common_back
import archeonotex.shared.generated.resources.common_cancel
import archeonotex.shared.generated.resources.common_delete
import archeonotex.shared.generated.resources.entry_site_label
import archeonotex.shared.generated.resources.common_edit
import archeonotex.shared.generated.resources.note_details_altitude
import archeonotex.shared.generated.resources.note_details_delete_message
import archeonotex.shared.generated.resources.note_details_delete_title
import archeonotex.shared.generated.resources.note_details_location
import archeonotex.shared.generated.resources.note_details_no_content
import archeonotex.shared.generated.resources.note_details_not_found
import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.domain.model.SyncStatus
import com.app.archeonotex.presentation.components.photos.PhotoGallerySection
import com.app.archeonotex.presentation.components.photos.PhotoViewerDialog
import com.app.archeonotex.presentation.theme.AppTheme
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Preview
@Composable
private fun NoteScreenPreview() {
    val now = Clock.System.now()
    AppTheme {
        NoteScreen(
            state = NoteState(
                isLoading = false,
                note = Note(
                    id = Uuid.random(),
                    siteId = Uuid.random(),
                    userId = Uuid.random(),
                    title = "Sonda 2, warstwa 3",
                    content = "Warstwa brązowa z fragmentami ceramiki i węgla drzewnego.",
                    latitude = 52.787,
                    longitude = 17.738,
                    altitude = 101.0,
                    recordedAt = now,
                    syncStatus = SyncStatus.PENDING,
                    version = 0,
                    deletedAt = null,
                    createdAt = now,
                    updatedAt = now,
                ),
            ),
            onAction = {},
            onEditClick = {},
            onNavigateBack = {},
        )
    }
}

@Composable
fun NoteScreen(
    state: NoteState,
    onAction: (NoteAction) -> Unit,
    onEditClick: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    val note = state.note
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var previewPhotoId by rememberSaveable { mutableStateOf<String?>(null) }
    val actionsEnabled = note != null && !state.isDeleting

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

            note == null -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.note_details_not_found),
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
                val siteText = state.siteLabel?.let { stringResource(Res.string.entry_site_label, it) }
                NoteHeader(
                    title = note.title,
                    subtitle = listOfNotNull(note.recordedAt.toDisplayDateTime(), siteText).joinToString("  ·  "),
                )

                NoteSection {
                    val content = note.content
                    Text(
                        text = if (content.isNullOrBlank()) stringResource(Res.string.note_details_no_content) else content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (content.isNullOrBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                    )
                }

                PhotoGallerySection(photos = state.photos, onPhotoClick = { previewPhotoId = it })

                val latitude = note.latitude
                val longitude = note.longitude
                if (latitude != null && longitude != null) {
                    NoteSection {
                        Text(
                            text = stringResource(Res.string.note_details_location),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${latitude.toCoordinate('N', 'S')}, ${longitude.toCoordinate('E', 'W')}",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        note.altitude?.let { altitude ->
                            Text(
                                text = stringResource(Res.string.note_details_altitude, altitude.roundToLong().toString()),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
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
                onAction(NoteAction.OnDeletePhotoConfirm(photo.id))
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.note_details_delete_title)) },
            text = { Text(stringResource(Res.string.note_details_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onAction(NoteAction.OnDeleteConfirm)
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
private fun NoteHeader(title: String, subtitle: String) {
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
private fun NoteSection(content: @Composable ColumnScope.() -> Unit) {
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