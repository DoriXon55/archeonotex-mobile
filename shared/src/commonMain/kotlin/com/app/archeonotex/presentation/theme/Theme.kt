package com.app.archeonotex.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = TerracottaDark,
    inversePrimary = TerracottaLight,
    secondary = NeutralOnSurfaceVar,
    onSecondary = Color.White,
    secondaryContainer = NeutralVariant,
    onSecondaryContainer = NeutralOnSurface,

    tertiary = ArtifactGoldTertiary,
    onTertiary = ArtifactGoldText,
    tertiaryContainer = ArtifactGoldPale,
    onTertiaryContainer = ArtifactGoldText,
    background = NeutralBackground,
    onBackground = NeutralOnSurface,
    surface = NeutralSurface,
    onSurface = NeutralOnSurface,
    surfaceVariant = NeutralVariant,
    onSurfaceVariant = NeutralOnSurfaceVar,
    surfaceTint = Color.Transparent,
    surfaceBright = NeutralSurface,
    surfaceDim = NeutralSurfaceDim,
    surfaceContainerLowest = NeutralSurface,
    surfaceContainerLow = NeutralSurface,
    surfaceContainer = NeutralSurface,
    surfaceContainerHigh = NeutralSurface,
    surfaceContainerHighest = NeutralVariant,

    inverseSurface = NeutralInverseSurface,
    inverseOnSurface = NeutralInverseOnSurface,

    outline = NeutralOutline,
    outlineVariant = NeutralOutlineVar,

    error = SemanticError,
    onError = Color.White,
    errorContainer = SemanticErrorLight,
    onErrorContainer = SemanticError,

    scrim = Color.Black
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val spacing = Spacing()
    val colorScheme = LightColorScheme

    CompositionLocalProvider(
        LocalSpacing provides spacing
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = AppShapes,
            typography = getAppTypography(),
            content = content
        )
    }
}

object AppTheme {
    val spacing: Spacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSpacing.current
}