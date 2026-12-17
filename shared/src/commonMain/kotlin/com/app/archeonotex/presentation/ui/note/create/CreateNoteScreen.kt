package com.app.archeonotex.presentation.ui.note.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_back
import archeonotex.shared.generated.resources.create_note_field_content
import archeonotex.shared.generated.resources.create_note_field_title
import archeonotex.shared.generated.resources.create_note_recorded_at
import archeonotex.shared.generated.resources.create_note_save
import archeonotex.shared.generated.resources.create_note_title
import archeonotex.shared.generated.resources.edit_note_title
import archeonotex.shared.generated.resources.entry_field_site
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.DictationButton
import com.app.archeonotex.presentation.components.forms.ArcheoDateField
import com.app.archeonotex.presentation.components.forms.ArcheoTextField
import com.app.archeonotex.presentation.components.forms.LocationField
import com.app.archeonotex.presentation.components.forms.SiteSelectField
import com.app.archeonotex.presentation.components.photos.PhotoFormSection
import com.app.archeonotex.presentation.components.photos.PhotoViewerDialog
import com.app.archeonotex.presentation.theme.AppTheme
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

@Preview
@Composable
private fun CreateNoteScreenPreview() {
    AppTheme {
        CreateNoteScreen(
            state = CreateNoteState(
                title = "Sonda 2, warstwa 3",
                content = "Warstwa brązowa z fragmentami ceramiki",
                isSpeechAvailable = true,
                isListening = true,
            ),
            onAction = {},
            onBackClick = {},
        )
    }
}

@Composable
fun CreateNoteScreen(
    state: CreateNoteState,
    onAction: (CreateNoteAction) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
){
    val spacing = AppTheme.spacing
    val tz = TimeZone.currentSystemDefault()
    var previewPhotoId by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (state.isEditMode) Res.string.edit_note_title else Res.string.create_note_title
                        ),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (!state.isLoading) {
                Column(modifier = Modifier.fillMaxWidth().imePadding()) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = spacing.screenHorizontal,
                                end = spacing.screenHorizontal,
                                top = spacing.medium,
                                bottom = spacing.extraLarge
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AppPrimaryButton(
                            text = stringResource(Res.string.create_note_save),
                            onClick = { onAction(CreateNoteAction.OnSaveClick) },
                            enabled = !state.isAddingPhoto,
                            loading = state.isSaving,
                            modifier = Modifier
                                .widthIn(max = 480.dp)
                                .fillMaxWidth()
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
        } else Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.large)
        ) {
            SiteSelectField(
                selectedId = state.siteId,
                options = state.sites,
                onSelect = { onAction(CreateNoteAction.OnSiteSelect(it)) },
                label = stringResource(Res.string.entry_field_site),
                enabled = !state.isSaving && !state.isEditMode,
            )

            ArcheoTextField(
                value = state.title,
                onValueChange = { onAction(CreateNoteAction.OnTitleChange(it)) },
                label = stringResource(Res.string.create_note_field_title),
                isError = state.titleError != null,
                errorMessage = state.titleError?.let { stringResource(it) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            ArcheoTextField(
                value = state.content,
                onValueChange = { onAction(CreateNoteAction.OnContentChange(it)) },
                label = stringResource(Res.string.create_note_field_content),
                singleLine = false,
                minLines = 4,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default,
                ),
                trailingIcon = if (state.isSpeechAvailable) {
                    {
                        DictationButton(
                            isListening = state.isListening,
                            onClick = { onAction(CreateNoteAction.OnMicClick) }
                        )
                    }
                } else null,
                modifier = Modifier.fillMaxWidth(),
            )

            ArcheoDateField(
                value = state.recordedAt.toLocalDateTime(tz).date,
                onValueChange = { date -> if (date != null) onAction(CreateNoteAction.OnRecordedDateChange(date)) },
                label = stringResource(Res.string.create_note_recorded_at),
            )

            LocationField(
                location = state.location,
                isLocating = state.isLocating,
                onAddClick = { onAction(CreateNoteAction.OnAddLocationClick) },
                onRemoveClick = { onAction(CreateNoteAction.OnRemoveLocationClick) }
            )

            PhotoFormSection(
                photos = state.photos,
                isAdding = state.isAddingPhoto,
                onTakePhoto = { onAction(CreateNoteAction.OnTakePhotoClick) },
                onPickPhotos = { onAction(CreateNoteAction.OnPickPhotosClick) },
                onRemovePhoto = { onAction(CreateNoteAction.OnRemovePhotoClick(it)) },
                onPhotoClick = { previewPhotoId = it },
                enabled = !state.isSaving,
            )
        }
    }

    state.photos.firstOrNull { it.id == previewPhotoId }?.let { photo ->
        PhotoViewerDialog(photo = photo, onDismiss = { previewPhotoId = null })
    }
}