package com.apptrackstudy.ui.theme

import androidx.compose.ui.graphics.Color

// =========================================================================
// Palet Warna "Jejak Ilmu" — Warm Paper & Ink Ramp
// Light: Warm off-white paper (#F7F4EE) & crisp paper card (#FDFBF7)
// Dark: Warm charcoal desk (#161513) & raised card (#1C1A18)
// Accent: Deep Pine Ink (#1B6A5D light / #5EC5B0 dark)
// =========================================================================

// --- LIGHT THEME (Warm Paper & Ink) ---
val PrimaryLight = Color(0xFF1B6A5D)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFDCEEE9)
val OnPrimaryContainerLight = Color(0xFF0E3831)

val SecondaryLight = Color(0xFF5E554A)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFEFE9DF)
val OnSecondaryContainerLight = Color(0xFF1F1B16)

val TertiaryLight = Color(0xFF7A5835)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFF3E7D9)
val OnTertiaryContainerLight = Color(0xFF2D1E0E)

val BackgroundLight = Color(0xFFF7F4EE)
val OnBackgroundLight = Color(0xFF1F1B16)
val SurfaceLight = Color(0xFFFDFBF7)
val OnSurfaceLight = Color(0xFF1F1B16)
val SurfaceVariantLight = Color(0xFFEFE9DF)
val OnSurfaceVariantLight = Color(0xFF5E554A)
val OutlineLight = Color(0xFF7B7266)
val OutlineVariantLight = Color(0x141F1B16) // 8% hairline from PrimaryText
val ErrorLight = Color(0xFFDC2626)
val ErrorContainerLight = Color(0xFFFEE2E2)

// --- DARK THEME (Warm Charcoal Desk) ---
val PrimaryDark = Color(0xFF5EC5B0)
val OnPrimaryDark = Color(0xFF0B2B25)
val PrimaryContainerDark = Color(0xFF163D36)
val OnPrimaryContainerDark = Color(0xFFD5F2EB)

val SecondaryDark = Color(0xFFAAA398)
val OnSecondaryDark = Color(0xFF1C1A18)
val SecondaryContainerDark = Color(0xFF262421)
val OnSecondaryContainerDark = Color(0xFFEFE9DE)

val TertiaryDark = Color(0xFFD9AE7E)
val OnTertiaryDark = Color(0xFF2E1E0D)
val TertiaryContainerDark = Color(0xFF35281B)
val OnTertiaryContainerDark = Color(0xFFF5E6D3)

val BackgroundDark = Color(0xFF161513)
val OnBackgroundDark = Color(0xFFEFE9DE)
val SurfaceDark = Color(0xFF1C1A18)
val OnSurfaceDark = Color(0xFFEFE9DE)
val SurfaceVariantDark = Color(0xFF262421)
val OnSurfaceVariantDark = Color(0xFFAAA398)
val OutlineDark = Color(0xFF8A847A)
val OutlineVariantDark = Color(0x14EFE9DE) // 8% hairline from PrimaryText
val ErrorDark = Color(0xFFE5484D)
val ErrorContainerDark = Color(0xFF3A1A1C)

// --- SEMANTIC COLORS (Toned to sit inside the Warm ramp) ---
val PositiveLight = Color(0xFF16A34A)
val PositiveDark = Color(0xFF4CC38A)
val WarningLight = Color(0xFFB45309)
val WarningDark = Color(0xFFE5A93B)
val NegativeLight = Color(0xFFDC2626)
val NegativeDark = Color(0xFFE5484D)

// =========================================================================
// 8 Warna Pigmen Tinta untuk Penanda Mata Kuliah (Subject Index Tabs)
// =========================================================================
val SubjectColors = listOf(
    Color(0xFF1B6A5D), // 0: Deep Pine
    Color(0xFF3D5A80), // 1: Slate Ink
    Color(0xFFB45309), // 2: Warm Ochre
    Color(0xFF9E4758), // 3: Muted Crimson
    Color(0xFF2A6F97), // 4: Steel Blue
    Color(0xFF6B5B95), // 5: Muted Plum
    Color(0xFFA0523B), // 6: Terracotta
    Color(0xFF4F774B)  // 7: Moss Green
)

/**
 * Mengambil warna aksen Subject secara aman berdasarkan index.
 */
fun getSubjectColor(index: Int): Color {
    val safeIndex = if (index >= 0) index % SubjectColors.size else 0
    return SubjectColors[safeIndex]
}
