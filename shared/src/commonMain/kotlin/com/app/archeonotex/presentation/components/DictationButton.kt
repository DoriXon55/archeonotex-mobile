package com.app.archeonotex.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.common_speech_start
import archeonotex.shared.generated.resources.common_speech_stop
import org.jetbrains.compose.resources.stringResource

@Composable
fun DictationButton(
    isListening: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier)
    {
        Icon(
            imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
            contentDescription = stringResource(
                if (isListening) Res.string.common_speech_stop else Res.string.common_speech_start
            ),
            tint = if (isListening) MaterialTheme.colorScheme.error else LocalContentColor.current
        )
    }
}