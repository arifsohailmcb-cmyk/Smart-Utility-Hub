package com.smartutilityhub.app.ui.theme

import androidx.compose.ui.graphics.Color

// Brand & Accent Palette — Electric Indigo + Teal + Warm Amber
val IndigoPrimary = Color(0xFF4F46E5)
val IndigoPrimaryDark = Color(0xFF818CF8)
val IndigoContainerLight = Color(0xFFE0E7FF)
val IndigoContainerDark = Color(0xFF282E5E)

val TealSecondary = Color(0xFF0D9488)
val TealSecondaryDark = Color(0xFF2DD4BF)
val TealContainerLight = Color(0xFFCCFBF1)
val TealContainerDark = Color(0xFF133A3A)

val AmberTertiary = Color(0xFFD97706)
val AmberTertiaryDark = Color(0xFFFBBF24)
val AmberContainerLight = Color(0xFFFEF3C7)
val AmberContainerDark = Color(0xFF3E2D12)

val RoseError = Color(0xFFE11D48)
val RoseErrorDark = Color(0xFFFB7185)
val RoseContainerLight = Color(0xFFFFE4E6)
val RoseContainerDark = Color(0xFF4C1524)

// Surfaces — Crisp porcelain (light) & midnight slate (dark)
val LightBackground = Color(0xFFF6F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFECEFF6)
val LightOutline = Color(0xFFD5DCE8)
val LightOutlineVariant = Color(0xFFE6EAF2)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)

val DarkBackground = Color(0xFF0B0F1A)
val DarkSurface = Color(0xFF131A2B)
val DarkSurfaceVariant = Color(0xFF1C253B)
val DarkOutline = Color(0xFF313E59)
val DarkOutlineVariant = Color(0xFF212C44)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)

// Note Color Accents (Light tint, Dark tint, Accent border)
data class NoteColorPalette(
    val name: String,
    val lightBg: Color,
    val darkBg: Color,
    val accent: Color
)

val NoteColorPalettes = listOf(
    NoteColorPalette("Indigo", Color(0xFFEEF2FF), Color(0xFF1E2447), Color(0xFF6366F1)),
    NoteColorPalette("Teal", Color(0xFFECFDF5), Color(0xFF132E2D), Color(0xFF14B8A6)),
    NoteColorPalette("Amber", Color(0xFFFFFBEB), Color(0xFF312614), Color(0xFFF59E0B)),
    NoteColorPalette("Rose", Color(0xFFFFF1F2), Color(0xFF351A25), Color(0xFFF43F5E)),
    NoteColorPalette("Sky", Color(0xFFF0F9FF), Color(0xFF14273A), Color(0xFF0EA5E9)),
    NoteColorPalette("Violet", Color(0xFFF5F3FF), Color(0xFF261D42), Color(0xFF8B5CF6))
)
