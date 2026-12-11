package com.app.archeonotex.presentation.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Motyw quiet: ciepłe szarości i jeden akcent (terakota).
// Nazwy zostają te same co wcześniej, więc reszta kodu kompiluje się bez zmian.
// Kontrast (WCAG 2.x) podany względem tła, na którym kolor występuje.

// ==========================================
// 1. AKCENT – TERRACOTTA (primary)
// ==========================================
val TerracottaPrimary = Color(0xFFB5541A)
val TerracottaContainer = Color(0xFFF6E9E0)
val TerracottaDark = Color(0xFF8A3A0E)
val TerracottaLight = Color(0xFFF0A07A)
val TerracottaDarkest = Color(0xFF3B1200)

// ==========================================
// 2. FOREST GREEN
// ==========================================
val ForestGreenContainer = Color(0xFFC8E6D2)
val ForestGreenLight = Color(0xFF7AB090)
val ForestGreenSecondary = Color(0xFF4A7C59)
val ForestGreenDark = Color(0xFF2D5E3C)
val ForestGreenDarkest = Color(0xFF0F2E1C)

// ==========================================
// 3. ARTIFACT GOLD (Tertiary)
// ==========================================
val ArtifactGoldPale = Color(0xFFFFF0D4)
val ArtifactGoldLight = Color(0xFFF0CC8A)
val ArtifactGoldTertiary = Color(0xFFD4A96A)
val ArtifactGoldDark = Color(0xFFA07830)
val ArtifactGoldText = Color(0xFF5C4010)

val ProBadgeGradient = Brush.linearGradient(
    listOf(ArtifactGoldTertiary, TerracottaPrimary)
)

// ==========================================
// 4. NEUTRALNE (tła, karty, tekst)
// ==========================================
val NeutralBackground = Color(0xFFF6F5F3)
val NeutralSurface = Color(0xFFFFFFFF)
val NeutralVariant = Color(0xFFEFEDEA)
val NeutralOutlineVar = Color(0xFFE3E0DB)
val NeutralOutline = Color(0xFF8C857D)
val NeutralOnSurface = Color(0xFF1D1B19)
val NeutralOnSurfaceVar = Color(0xFF57524C)
val NeutralOnSurfaceSubtle = Color(0xFF6B655E)
val NeutralSurfaceDim = Color(0xFFE6E3DF)
val NeutralInverseSurface = Color(0xFF2B2825)
val NeutralInverseOnSurface = Color(0xFFF6F5F3)

// ==========================================
// 5. KOLORY SEMANTYCZNE I STATUSY
// ==========================================
val SemanticError = Color(0xFFB3261E)
val SemanticErrorLight = Color(0xFFFBEAE8)

val SemanticSuccess = Color(0xFF2F6B3A)
val SemanticSuccessLight = Color(0xFFE6F0E7)

val SemanticWarning = Color(0xFFE65100)
val SemanticWarningLight = Color(0xFFFFF3E0)