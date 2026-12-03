package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.AccentPreset

// Dark Surfaces (Charcoal / Black)
val DarkBackground = Color(0xFF0D1015)
val DarkSurface = Color(0xFF141820)
val DarkSurfaceElevated = Color(0xFF1B212C)
val DarkSurfaceSubtle = Color(0xFF11151C)
val DarkBorder = Color(0xFF283140)
val DarkBorderSubtle = Color(0xFF1F2633)
val DarkTextPrimary = Color(0xFFEEF1F6)
val DarkTextSecondary = Color(0xFF939EAE)
val DarkTextMuted = Color(0xFF6B7688)

// Light Surfaces (Crisp Technical Paper)
val LightBackground = Color(0xFFF4F6F9)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceElevated = Color(0xFFEBEFF5)
val LightSurfaceSubtle = Color(0xFFF0F2F6)
val LightBorder = Color(0xFFD2DAE6)
val LightBorderSubtle = Color(0xFFE1E6EE)
val LightTextPrimary = Color(0xFF11161F)
val LightTextSecondary = Color(0xFF525E70)
val LightTextMuted = Color(0xFF7B8698)

// Semantic Status Colors (Muted, Non-Neon)
val StatusSuccessDark = Color(0xFF4B8B6B)
val StatusSuccessContainerDark = Color(0xFF162820)
val StatusSuccessLight = Color(0xFF236647)
val StatusSuccessContainerLight = Color(0xFFE4F2EB)

val StatusWarningDark = Color(0xFFB38B45)
val StatusWarningContainerDark = Color(0xFF2B2314)
val StatusWarningLight = Color(0xFF8A611C)
val StatusWarningContainerLight = Color(0xFFF6EFE0)

val StatusDangerDark = Color(0xFFC25E5E)
val StatusDangerContainerDark = Color(0xFF2E1718)
val StatusDangerLight = Color(0xFFA33939)
val StatusDangerContainerLight = Color(0xFFF9E7E7)

val CodeEditorBgDark = Color(0xFF0A0D12)
val CodeEditorBgLight = Color(0xFF151922)
val CodeEditorBorder = Color(0xFF242D3B)
val CodeEditorText = Color(0xFFE5EAF2)
val CodeEditorLineNumber = Color(0xFF59657A)

data class AccentPalette(
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val swatch: Color
)

fun accentPaletteFor(preset: AccentPreset): AccentPalette = when (preset) {
    AccentPreset.NAVY -> AccentPalette(
        darkPrimary = Color(0xFF3E6CA8),
        darkOnPrimary = Color(0xFFF4F7FB),
        darkPrimaryContainer = Color(0xFF182C47),
        darkOnPrimaryContainer = Color(0xFFD2E2F7),
        lightPrimary = Color(0xFF1D3B63),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFDCE7F5),
        lightOnPrimaryContainer = Color(0xFF122642),
        swatch = Color(0xFF1E3A5F)
    )
    AccentPreset.SLATE -> AccentPalette(
        darkPrimary = Color(0xFF6B809A),
        darkOnPrimary = Color(0xFFF4F7FB),
        darkPrimaryContainer = Color(0xFF222B36),
        darkOnPrimaryContainer = Color(0xFFD7E0EA),
        lightPrimary = Color(0xFF43556B),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFE1E7EE),
        lightOnPrimaryContainer = Color(0xFF1F2B38),
        swatch = Color(0xFF4A5D73)
    )
    AccentPreset.FOREST -> AccentPalette(
        darkPrimary = Color(0xFF4E8A75),
        darkOnPrimary = Color(0xFFF2F8F6),
        darkPrimaryContainer = Color(0xFF193028),
        darkOnPrimaryContainer = Color(0xFFCDE5DC),
        lightPrimary = Color(0xFF265445),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFDCECE6),
        lightOnPrimaryContainer = Color(0xFF143127),
        swatch = Color(0xFF2E5E4E)
    )
    AccentPreset.STEEL -> AccentPalette(
        darkPrimary = Color(0xFF5689AD),
        darkOnPrimary = Color(0xFFF4F8FB),
        darkPrimaryContainer = Color(0xFF1A2F3E),
        darkOnPrimaryContainer = Color(0xFFCFE4F2),
        lightPrimary = Color(0xFF2D5978),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFDCEAF3),
        lightOnPrimaryContainer = Color(0xFF17354A),
        swatch = Color(0xFF3B6785)
    )
    AccentPreset.OCHRE -> AccentPalette(
        darkPrimary = Color(0xFFB5894B),
        darkOnPrimary = Color(0xFF17130B),
        darkPrimaryContainer = Color(0xFF332615),
        darkOnPrimaryContainer = Color(0xFFEFDEC4),
        lightPrimary = Color(0xFF7D5822),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFF3E8D6),
        lightOnPrimaryContainer = Color(0xFF3D290D),
        swatch = Color(0xFF8A632B)
    )
}
