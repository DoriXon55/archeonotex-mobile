package com.app.archeonotex.presentation.ui.conflicts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_back
import archeonotex.shared.generated.resources.conflict_delete_anyway
import archeonotex.shared.generated.resources.conflict_keep_server
import archeonotex.shared.generated.resources.conflict_mine
import archeonotex.shared.generated.resources.conflict_no_differences
import archeonotex.shared.generated.resources.conflict_reason_edited
import archeonotex.shared.generated.resources.conflict_restore_mine
import archeonotex.shared.generated.resources.conflict_server
import archeonotex.shared.generated.resources.conflict_type_note
import archeonotex.shared.generated.resources.conflict_value_empty
import archeonotex.shared.generated.resources.conflict_value_no
import archeonotex.shared.generated.resources.conflict_value_yes
import archeonotex.shared.generated.resources.conflicts_empty
import archeonotex.shared.generated.resources.conflicts_hint_actions
import archeonotex.shared.generated.resources.conflicts_title
import archeonotex.shared.generated.resources.create_note_field_content
import archeonotex.shared.generated.resources.create_note_field_title
import archeonotex.shared.generated.resources.settings_sync_conflicts_hint
import com.app.archeonotex.presentation.components.AppCard
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.AppSecondaryButton
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.NeutralOnSurfaceSubtle
import com.app.archeonotex.presentation.theme.tabularNumbers
import com.app.archeonotex.presentation.ui.items.CONFLICT_FALSE
import com.app.archeonotex.presentation.ui.items.CONFLICT_TRUE
import com.app.archeonotex.presentation.ui.items.ConflictFieldUi
import com.app.archeonotex.presentation.ui.items.ConflictUiItem
import org.jetbrains.compose.resources.stringResource

@Preview
@Composable
private fun ConflictsScreenPreview() {
    AppTheme {
        ConflictsScreen(
            state = ConflictsState(
                isLoading = false,
                conflicts = listOf(
                    ConflictUiItem(
                        id = 1,
                        type = Res.string.conflict_type_note,
                        title = "Wykop 2, warstwa 3",
                        reason = Res.string.conflict_reason_edited,
                        createdAt = "28.10.2026, 14:30",
                        fields = listOf(
                            ConflictFieldUi(Res.string.create_note_field_title, "Wykop 2, warstwa 3", "Wykop 2 – warstwa III"),
                            ConflictFieldUi(Res.string.create_note_field_content, "Ceramika w stropie.", null),
                        ),
                        canRestore = true,
                        restoreDeletes = false,
                    ),
                ),
            ),
            onAction = {},
            onNavigateBack = {},
        )
    }
}

@Composable
fun ConflictsScreen(
    state: ConflictsState,
    onAction: (ConflictsAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.conflicts_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.common_back))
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
            state.isLoading -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            state.conflicts.isEmpty() -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(Res.string.conflicts_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(spacing.large),
                )
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(
                    horizontal = spacing.screenHorizontal, vertical = spacing.large,
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                item(key = "hint") {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                        Text(
                            text = stringResource(Res.string.settings_sync_conflicts_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(spacing.iconSmall)
                            )
                            Text(
                                text = stringResource(Res.string.conflicts_hint_actions),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                items(state.conflicts, key = { it.id }) { conflict ->
                    ConflictCard(
                        conflict = conflict,
                        isBusy = conflict.id in state.busyIds,
                        onKeepServer = { onAction(ConflictsAction.OnKeepServerClick(conflict.id)) },
                        onRestoreMine = { onAction(ConflictsAction.OnRestoreMineClick(conflict.id)) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun ConflictCard(
    conflict: ConflictUiItem,
    isBusy: Boolean,
    onKeepServer: () -> Unit,
    onRestoreMine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                Text(
                    text = "${stringResource(conflict.type)} · ${conflict.createdAt}",
                    style = MaterialTheme.typography.labelLarge.tabularNumbers,
                    color = NeutralOnSurfaceSubtle,
                )
                Text(
                    text = conflict.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(conflict.reason),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            if (conflict.fields.isEmpty()) {
                Text(
                    text = stringResource(Res.string.conflict_no_differences),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                conflict.fields.forEach { field -> FieldDiff(field, showServer = !conflict.onlyMine) }
            }
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                if (conflict.canRestore) {
                    AppPrimaryButton(
                        text = stringResource(
                            if (conflict.restoreDeletes) Res.string.conflict_delete_anyway
                            else Res.string.conflict_restore_mine
                        ),
                        onClick = onRestoreMine,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                AppSecondaryButton(
                    text = stringResource(Res.string.conflict_keep_server),
                    onClick = onKeepServer,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun FieldDiff(field: ConflictFieldUi, showServer: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.extraSmall)) {
        Text(
            text = stringResource(field.label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ValueLine(prefix = stringResource(Res.string.conflict_mine), value = field.mine)
        if (showServer) ValueLine(prefix = stringResource(Res.string.conflict_server), value = field.server)
    }
}

@Composable
private fun ValueLine(prefix: String, value: String?) {
    val shown = when (value) {
        null -> stringResource(Res.string.conflict_value_empty)
        CONFLICT_TRUE -> stringResource(Res.string.conflict_value_yes)
        CONFLICT_FALSE -> stringResource(Res.string.conflict_value_no)
        else -> value
    }
    Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.medium)) {
        Text(
            text = prefix,
            style = MaterialTheme.typography.labelLarge,
            color = NeutralOnSurfaceSubtle,
            modifier = Modifier.width(64.dp)
        )
        Text(
            text = shown,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}