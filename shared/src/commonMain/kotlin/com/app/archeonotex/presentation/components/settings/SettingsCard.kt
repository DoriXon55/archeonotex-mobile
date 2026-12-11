package com.app.archeonotex.presentation.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.app.archeonotex.presentation.components.AppCard
import com.app.archeonotex.presentation.theme.AppTheme

@Composable
fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppTheme.spacing.cardContentPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.medium),
        ) { content() }
    }
}