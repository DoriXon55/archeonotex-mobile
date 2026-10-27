package com.app.archeonotex.presentation.ui.reminder.create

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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_back
import archeonotex.shared.generated.resources.common_cancel
import archeonotex.shared.generated.resources.common_delete
import archeonotex.shared.generated.resources.create_reminder_date
import archeonotex.shared.generated.resources.create_reminder_description
import archeonotex.shared.generated.resources.create_reminder_field_title
import archeonotex.shared.generated.resources.create_reminder_save
import archeonotex.shared.generated.resources.create_reminder_title
import archeonotex.shared.generated.resources.edit_reminder_title
import archeonotex.shared.generated.resources.reminder_delete_message
import archeonotex.shared.generated.resources.reminder_delete_title
import com.app.archeonotex.presentation.components.forms.ArcheoDateField
import com.app.archeonotex.presentation.components.forms.ArcheoTextField
import com.app.archeonotex.presentation.theme.AppTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Preview
@Composable
private fun CreateReminderScreenPreview() {
    AppTheme {
        CreateReminderScreen(
            state = CreateReminderState(
                title = "Zamówić konserwację ceramiki",
                description = "Pracownia w Toruniu, kontakt przez muzeum",
                remindAt = LocalDate(2026, 11, 20),
                isEditMode = true,
            ),
            onAction = {},
            onBackClick = {},
        )
    }
}

@Composable
fun CreateReminderScreen(
    state: CreateReminderState,
    onAction: (CreateReminderAction) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (state.isEditMode) Res.string.edit_reminder_title else Res.string.create_reminder_title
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
                actions = {
                    if (state.isEditMode) {
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !state.isLoading && !state.isSaving,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(Res.string.common_delete),
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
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
                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.screenVertical),
            verticalArrangement = Arrangement.spacedBy(spacing.large),
        ) {
            ArcheoTextField(
                value = state.title,
                onValueChange = { onAction(CreateReminderAction.OnTitleChange(it)) },
                label = stringResource(Res.string.create_reminder_field_title),
                isError = state.titleError != null,
                errorMessage = state.titleError?.let { stringResource(it) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            ArcheoTextField(
                value = state.description,
                onValueChange = { onAction(CreateReminderAction.OnDescriptionChange(it)) },
                label = stringResource(Res.string.create_reminder_description),
                singleLine = false,
                minLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            ArcheoDateField(
                value = state.remindAt,
                onValueChange = { onAction(CreateReminderAction.OnRemindAtChange(it)) },
                label = stringResource(Res.string.create_reminder_date),
                isError = state.remindAtError != null,
                errorMessage = state.remindAtError?.let { stringResource(it) },
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = { onAction(CreateReminderAction.OnSaveClick) },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(Res.string.create_reminder_save)) }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.reminder_delete_title)) },
            text = { Text(stringResource(Res.string.reminder_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onAction(CreateReminderAction.OnDeleteConfirm)
                }) {
                    Text(
                        text = stringResource(Res.string.common_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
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