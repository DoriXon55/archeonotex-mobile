package com.app.archeonotex.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class Spacing(
    val default: Dp = 0.dp,
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val extraLarge: Dp = 20.dp,
    val xxl: Dp = 24.dp,
    val huge: Dp = 32.dp,
    val giant: Dp = 48.dp,
    val screenHorizontal: Dp = 20.dp,
    val screenVertical: Dp = 24.dp,
    val cardContentPadding: Dp = 16.dp,
    val buttonHeight: Dp = 52.dp,
    val inputHeight: Dp = 56.dp,
    val touchTarget: Dp = 48.dp,
    val iconSmall: Dp = 16.dp,
    val iconButton: Dp = 20.dp,
    val iconMedium: Dp = 24.dp,
    val iconLarge: Dp = 32.dp
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }