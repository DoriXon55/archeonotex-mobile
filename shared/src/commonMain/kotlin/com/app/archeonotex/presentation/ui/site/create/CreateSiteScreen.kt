package com.app.archeonotex.presentation.ui.site.create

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_back
import archeonotex.shared.generated.resources.create_site_numbers_hint
import archeonotex.shared.generated.resources.create_site_save
import archeonotex.shared.generated.resources.create_site_section_numbers
import archeonotex.shared.generated.resources.create_site_title
import archeonotex.shared.generated.resources.edit_site_title
import archeonotex.shared.generated.resources.site_field_azp_area
import archeonotex.shared.generated.resources.site_field_azp_number
import archeonotex.shared.generated.resources.site_field_description
import archeonotex.shared.generated.resources.site_field_locality
import archeonotex.shared.generated.resources.site_field_locality_number
import archeonotex.shared.generated.resources.site_field_name
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.forms.ArcheoTextField
import com.app.archeonotex.presentation.components.forms.LocationField
import com.app.archeonotex.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun CreateSiteScreen(
    state: CreateSiteState,
    onAction: (CreateSiteAction) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    val next = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
    val code = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Next)

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(if (state.isEditMode) Res.string.edit_site_title else Res.string.create_site_title))
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
        } else Column(
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.large)
        ) {
            ArcheoTextField(
                value = state.locality,
                onValueChange = { onAction(CreateSiteAction.OnLocalityChange(it)) },
                label = stringResource(Res.string.site_field_locality),
                isError = state.localityError != null,
                errorMessage = state.localityError?.let { stringResource(it) },
                keyboardOptions = next,
                modifier = Modifier.fillMaxWidth()
            )

            ArcheoTextField(
                value = state.name,
                onValueChange = { onAction(CreateSiteAction.OnNameChange(it)) },
                label = stringResource(Res.string.site_field_name),
                keyboardOptions = next,
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                Text(
                    text = stringResource(Res.string.create_site_section_numbers),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(Res.string.create_site_numbers_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            ArcheoTextField(
                value = state.localityNumber,
                onValueChange = { onAction(CreateSiteAction.OnLocalityNumberChange(it)) },
                label = stringResource(Res.string.site_field_locality_number),
                keyboardOptions = code,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
                ArcheoTextField(
                    value = state.azpArea,
                    onValueChange = { onAction(CreateSiteAction.OnAzpAreaChange(it)) },
                    label = stringResource(Res.string.site_field_azp_area),
                    keyboardOptions = code,
                    modifier = Modifier.weight(1f)
                )
                ArcheoTextField(
                    value = state.azpNumber,
                    onValueChange = { onAction(CreateSiteAction.OnAzpNumberChange(it)) },
                    label = stringResource(Res.string.site_field_azp_number),
                    keyboardOptions = code,
                    modifier = Modifier.weight(1f)
                )
            }

            ArcheoTextField(
                value = state.description,
                onValueChange = { onAction(CreateSiteAction.OnDescriptionChange(it)) },
                label = stringResource(Res.string.site_field_description),
                singleLine = false,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            LocationField(
                location = state.location,
                isLocating = state.isLocating,
                onAddClick = { onAction(CreateSiteAction.OnAddLocationClick) },
                onRemoveClick = { onAction(CreateSiteAction.OnRemoveLocationClick) }
            )

            AppPrimaryButton(
                text = stringResource(Res.string.create_site_save),
                onClick = { onAction(CreateSiteAction.OnSaveClick) },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
private fun CreateSiteScreenPreview() {
    AppTheme {
        CreateSiteScreen(
            state = CreateSiteState(locality = "Tczew", localityNumber = "34", azpArea = "17-45", azpNumber = "100"),
            onAction = {},
            onBackClick = {},
        )
    }
}