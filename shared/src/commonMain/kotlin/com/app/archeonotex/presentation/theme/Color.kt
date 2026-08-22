package com.app.archeonotex.presentation.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ==========================================
// 1. TERRACOTTA (Primary)
// ==========================================
val TerracottaContainer = Color(0xFFFFD8C5)
val TerracottaLight = Color(0xFFF0A07A)
val TerracottaPrimary = Color(0xFFB5541A) // WCAG AA 4.7:1 na białym
val TerracottaDark = Color(0xFF823300)    // WCAG AAA dla małych tekstów < 18px
val TerracottaDarkest = Color(0xFF3B1200)

// ==========================================
// 2. FOREST GREEN (Secondary)
// ==========================================
val ForestGreenContainer = Color(0xFFC8E6D2)
val ForestGreenLight = Color(0xFF7AB090)
val ForestGreenSecondary = Color(0xFF4A7C59)
val ForestGreenDark = Color(0xFF2D5E3C)
val ForestGreenDarkest = Color(0xFF0F2E1C)

// ==========================================
// 3. ARTIFACT GOLD (Tertiary / PRO)
// ==========================================
val ArtifactGoldPale = Color(0xFFFFF0D4)   // Tło PRO badge
val ArtifactGoldLight = Color(0xFFF0CC8A)  // Border PRO badge
val ArtifactGoldTertiary = Color(0xFFD4A96A) // Duże ikony, dekoracje
val ArtifactGoldDark = Color(0xFFA07830)
val ArtifactGoldText = Color(0xFF5C4010)   // Tekst PRO badge (spełnia AA)

// PRO Gradient (Gold -> Terracotta, kąt 135 stopni)
val ProBadgeGradient = Brush.linearGradient(
    listOf(ArtifactGoldTertiary, TerracottaPrimary)
)

// ==========================================
// 4. WARM NEUTRAL SYSTEM (Tła, Karty, Tekst)
// ==========================================
val NeutralBackground = Color(0xFFFBF7F4)   // Główne tło ekranu (pergamin)
val NeutralSurface = Color(0xFFFFFBF8)      // Karty, kontenery
val NeutralVariant = Color(0xFFF4EDE8)      // Tło pól tekstowych, inputów
val NeutralOutlineVar = Color(0xFFD9C4BF)   // Dividery, subtelne linie
val NeutralOutline = Color(0xFF857370)      // Ramki o mocnym kontraście (border AA)
val NeutralOnSurface = Color(0xFF1E1916)    // Główny nagłówek i body text (AAA 18:1)
val NeutralOnSurfaceVar = Color(0xFF534340) // Podtytuły, hinty, daty, placeholdery

// ==========================================
// 5. KOLORY SEMANTYCZNE & STATUSY
// ==========================================
val SemanticError = Color(0xFFBA1A1A)
val SemanticErrorLight = Color(0xFFFFE8EE)

val SemanticSuccess = Color(0xFF2E7D32)
val SemanticSuccessLight = Color(0xFFE8F5E9)

val SemanticWarning = Color(0xFFE65100)
val SemanticWarningLight = Color(0xFFFFF3E0)
