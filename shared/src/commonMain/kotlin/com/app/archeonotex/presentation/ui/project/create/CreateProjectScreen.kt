package com.app.archeonotex.presentation.ui.project.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import archeonotex.shared.generated.resources.create_project_azp
import archeonotex.shared.generated.resources.create_project_description
import archeonotex.shared.generated.resources.create_project_location
import archeonotex.shared.generated.resources.create_project_name
import archeonotex.shared.generated.resources.create_project_permit
import archeonotex.shared.generated.resources.create_project_permit_expires
import archeonotex.shared.generated.resources.create_project_permit_issued
import archeonotex.shared.generated.resources.create_project_report_deadline
import archeonotex.shared.generated.resources.create_project_save
import archeonotex.shared.generated.resources.create_project_title
import archeonotex.shared.generated.resources.edit_project_save
import archeonotex.shared.generated.resources.edit_project_title
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.forms.ArcheoDateField
import com.app.archeonotex.presentation.components.forms.ArcheoTextField
import com.app.archeonotex.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource


@Composable
fun CreateProjectScreen(
    state: CreateProjectState,
    onAction: (CreateProjectAction) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = AppTheme.spacing

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (state.isEditMode) Res.string.edit_project_title else Res.string.create_project_title
                        )
                    )
                },
                navigationIcon = { IconButton(onClick = onBackClick){
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.common_back)
                    )
                } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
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
        )
        {
            ArcheoTextField(
                value = state.name,
                onValueChange = { onAction(CreateProjectAction.OnNameChange(it)) },
                label = stringResource(Res.string.create_project_name),
                isError = state.nameError != null,
                errorMessage = state.nameError?.let { stringResource(it) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            ArcheoTextField(
                value = state.locationName,
                onValueChange = { onAction(CreateProjectAction.OnLocationChange(it)) },
                label = stringResource(Res.string.create_project_location),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            ArcheoTextField(
                value = state.azpNumber,
                onValueChange = { onAction(CreateProjectAction.OnAzpNumberChange(it)) },
                label = stringResource(Res.string.create_project_azp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            ArcheoTextField(
                value = state.permitNumber,
                onValueChange = { onAction(CreateProjectAction.OnPermitNumberChange(it)) },
                label = stringResource(Res.string.create_project_permit),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            ArcheoTextField(
                value = state.description,
                onValueChange = { onAction(CreateProjectAction.OnDescriptionChange(it)) },
                label = stringResource(Res.string.create_project_description),
                singleLine = false,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            ArcheoDateField(
                value = state.permitIssuedAt,
                onValueChange = { onAction(CreateProjectAction.OnPermitIssuedChange(it)) },
                label = stringResource(Res.string.create_project_permit_issued),
                modifier = Modifier.fillMaxWidth()
            )

            ArcheoDateField(
                value = state.permitExpiresAt,
                onValueChange = { onAction(CreateProjectAction.OnPermitExpiresChange(it)) },
                label = stringResource(Res.string.create_project_permit_expires),
                isError = state.permitExpiresError != null,
                errorMessage = state.permitExpiresError?.let { stringResource(it) },
                modifier = Modifier.fillMaxWidth()
            )

            ArcheoDateField(
                value = state.reportDeadlineAt,
                onValueChange = { onAction(CreateProjectAction.OnReportDeadlineChange(it)) },
                label = stringResource(Res.string.create_project_report_deadline),
                modifier = Modifier.fillMaxWidth()
            )


            AppPrimaryButton(
                text = stringResource(
                    if (state.isEditMode) Res.string.edit_project_save else Res.string.create_project_save
                ),
                onClick = {onAction(CreateProjectAction.OnSaveClick)},
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
private fun CreateProjectScreenPreview(){
    AppTheme{
        CreateProjectScreen(
            state = CreateProjectState(name = "Biskupin - Sektor 3"),
            onAction = {},
            onBackClick = {  }
        )
    }
}