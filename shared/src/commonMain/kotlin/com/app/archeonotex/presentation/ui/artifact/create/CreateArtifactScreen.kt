package com.app.archeonotex.presentation.ui.artifact.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_back
import archeonotex.shared.generated.resources.create_artifact_field_condition
import archeonotex.shared.generated.resources.create_artifact_field_context
import archeonotex.shared.generated.resources.create_artifact_field_depth
import archeonotex.shared.generated.resources.create_artifact_field_dimensions
import archeonotex.shared.generated.resources.create_artifact_field_material
import archeonotex.shared.generated.resources.create_artifact_field_name
import archeonotex.shared.generated.resources.create_artifact_field_number
import archeonotex.shared.generated.resources.create_artifact_field_weight
import archeonotex.shared.generated.resources.create_artifact_name_required
import archeonotex.shared.generated.resources.create_artifact_number_required
import archeonotex.shared.generated.resources.create_artifact_recorded_at
import archeonotex.shared.generated.resources.create_artifact_save
import archeonotex.shared.generated.resources.create_artifact_title
import archeonotex.shared.generated.resources.edit_artifact_title
import com.app.archeonotex.domain.model.GeoPoint
import com.app.archeonotex.presentation.components.DictationButton
import com.app.archeonotex.presentation.components.forms.ArcheoDateField
import com.app.archeonotex.presentation.components.forms.ArcheoTextField
import com.app.archeonotex.presentation.components.forms.LocationField
import com.app.archeonotex.presentation.components.photos.PhotoFormSection
import com.app.archeonotex.presentation.components.photos.PhotoViewerDialog
import com.app.archeonotex.presentation.theme.AppTheme
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

@Composable
fun CreateArtifactScreen(
    state: CreateArtifactState,
    onAction: (CreateArtifactAction) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                            if (state.isEditMode) Res.string.edit_artifact_title else Res.string.create_artifact_title
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.screenVertical),
            verticalArrangement = Arrangement.spacedBy(spacing.large),
        ) {
            ArcheoTextField(
                value = state.number,
                onValueChange = { onAction(CreateArtifactAction.OnNumberChange(it)) },
                label = stringResource(Res.string.create_artifact_field_number),
                isError = state.numberError != null,
                errorMessage = state.numberError?.let { stringResource(it) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            ArcheoTextField(
                value = state.name,
                onValueChange = { onAction(CreateArtifactAction.OnNameChange(it)) },
                label = stringResource(Res.string.create_artifact_field_name),
                isError = state.nameError != null,
                errorMessage = state.nameError?.let { stringResource(it) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            ArcheoTextField(
                value = state.context,
                onValueChange = { onAction(CreateArtifactAction.OnContextChange(it)) },
                label = stringResource(Res.string.create_artifact_field_context),
                singleLine = false,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default,
                ),
                trailingIcon = if (state.isSpeechAvailable) {
                    {
                        DictationButton(
                            isListening = state.isListening,
                            onClick = { onAction(CreateArtifactAction.OnMicClick) },
                        )
                    }
                } else null,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ArcheoTextField(
                    value = state.depth,
                    onValueChange = { onAction(CreateArtifactAction.OnDepthChange(it)) },
                    label = stringResource(Res.string.create_artifact_field_depth),
                    isError = state.depthError != null,
                    errorMessage = state.depthError?.let { stringResource(it) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.weight(1f),
                )
                ArcheoTextField(
                    value = state.weight,
                    onValueChange = { onAction(CreateArtifactAction.OnWeightChange(it)) },
                    label = stringResource(Res.string.create_artifact_field_weight),
                    isError = state.weightError != null,
                    errorMessage = state.weightError?.let { stringResource(it) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.weight(1f),
                )
            }

            ArcheoTextField(
                value = state.material,
                onValueChange = { onAction(CreateArtifactAction.OnMaterialChange(it)) },
                label = stringResource(Res.string.create_artifact_field_material),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            ArcheoTextField(
                value = state.dimensions,
                onValueChange = { onAction(CreateArtifactAction.OnDimensionsChange(it)) },
                label = stringResource(Res.string.create_artifact_field_dimensions),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            ArcheoTextField(
                value = state.condition,
                onValueChange = { onAction(CreateArtifactAction.OnConditionChange(it)) },
                label = stringResource(Res.string.create_artifact_field_condition),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            ArcheoDateField(
                value = state.recordedAt.toLocalDateTime(tz).date,
                onValueChange = { date ->
                    if (date != null) onAction(CreateArtifactAction.OnRecordedDateChange(date))
                },
                label = stringResource(Res.string.create_artifact_recorded_at),
            )

            LocationField(
                location = state.location,
                isLocating = state.isLocating,
                onAddClick = { onAction(CreateArtifactAction.OnAddLocationClick) },
                onRemoveClick = { onAction(CreateArtifactAction.OnRemoveLocationClick) },
            )

            PhotoFormSection(
                photos = state.photos,
                isAdding = state.isAddingPhoto,
                onTakePhoto = { onAction(CreateArtifactAction.OnTakePhotoClick) },
                onPickPhotos = { onAction(CreateArtifactAction.OnPickPhotosClick) },
                onRemovePhoto = { onAction(CreateArtifactAction.OnRemovePhotoClick(it)) },
                onPhotoClick = { previewPhotoId = it },
                enabled = !state.isSaving,
            )

            Button(
                onClick = { onAction(CreateArtifactAction.OnSaveClick) },
                enabled = !state.isSaving && !state.isAddingPhoto,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(Res.string.create_artifact_save)) }
        }
    }

    state.photos.firstOrNull { it.id == previewPhotoId }?.let { photo ->
        PhotoViewerDialog(photo = photo, onDismiss = { previewPhotoId = null })
    }
}

@Preview
@Composable
private fun CreateArtifactScreenFilledPreview() {
    AppTheme {
        CreateArtifactScreen(
            state = CreateArtifactState(
                number = "12/2026",
                name = "Fragment naczynia glinianego",
                context = "Warstwa 3, obiekt 12",
                depth = "45,5",
                weight = "120",
                material = "Ceramika",
                dimensions = "8 × 6 × 1 cm",
                condition = "Dobry",
                location = GeoPoint(52.787, 17.738, 95.0),
            ),
            onAction = {},
            onBackClick = {},
        )
    }
}

@Preview
@Composable
private fun CreateArtifactScreenErrorsPreview() {
    AppTheme {
        CreateArtifactScreen(
            state = CreateArtifactState(
                numberError = Res.string.create_artifact_number_required,
                nameError = Res.string.create_artifact_name_required,
            ),
            onAction = {},
            onBackClick = {},
        )
    }
}