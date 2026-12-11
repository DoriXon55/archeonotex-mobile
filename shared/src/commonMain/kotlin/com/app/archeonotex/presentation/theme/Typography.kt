package com.app.archeonotex.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.inter_bold
import archeonotex.shared.generated.resources.inter_medium
import archeonotex.shared.generated.resources.inter_regular
import archeonotex.shared.generated.resources.inter_semibold
import org.jetbrains.compose.resources.Font


@Composable
fun getInterFontFamily() = FontFamily(
    Font(Res.font.inter_regular, FontWeight.Normal),
    Font(Res.font.inter_medium, FontWeight.Medium),
    Font(Res.font.inter_semibold, FontWeight.SemiBold),
    Font(Res.font.inter_bold, FontWeight.Bold)
)

val TextStyle.tabularNumbers: TextStyle
    get() = copy(fontFeatureSettings = "tnum")

private fun style(
    family: FontFamily,
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    letterSpacingEm: Double = 0.0
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacingEm.em
)


@Composable
fun getAppTypography(): Typography {
    val inter = getInterFontFamily()
    val base = Typography()

    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = inter),
        displayMedium = base.displayMedium.copy(fontFamily = inter),
        displaySmall = base.displaySmall.copy(fontFamily = inter),
        headlineLarge = style(inter, FontWeight.SemiBold, 32, 40, -0.02),
        headlineMedium = style(inter, FontWeight.SemiBold, 28, 36, -0.02),
        headlineSmall = style(inter, FontWeight.SemiBold, 24, 32, -0.01),
        titleLarge = style(inter, FontWeight.SemiBold, 22, 28),
        titleMedium = style(inter, FontWeight.SemiBold, 16, 24),
        titleSmall = style(inter, FontWeight.SemiBold, 14, 20),
        bodyLarge = style(inter, FontWeight.Normal, 16, 24),
        bodyMedium = style(inter, FontWeight.Normal, 14, 20),
        bodySmall = style(inter, FontWeight.Medium, 12, 16),
        labelLarge = style(inter, FontWeight.Medium, 14, 20),
        labelMedium = style(inter, FontWeight.Medium, 12, 16),
        labelSmall = style(inter, FontWeight.Medium, 11, 16)
    )
}