package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AccentPreset

@Immutable
data class DevDeskExtendedColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val subtleSurface: Color,
    val borderSubtle: Color,
    val textMuted: Color
)

val LocalDevDeskColors = staticCompositionLocalOf {
    DevDeskExtendedColors(
        success = StatusSuccessDark,
        successContainer = StatusSuccessContainerDark,
        warning = StatusWarningDark,
        warningContainer = StatusWarningContainerDark,
        danger = StatusDangerDark,
        dangerContainer = StatusDangerContainerDark,
        subtleSurface = DarkSurfaceSubtle,
        borderSubtle = DarkBorderSubtle,
        textMuted = DarkTextMuted
    )
}

val DevDeskShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun DevDeskTheme(
    darkTheme: Boolean = true,
    accentPreset: AccentPreset = AccentPreset.NAVY,
    content: @Composable () -> Unit
) {
    val accent = accentPaletteFor(accentPreset)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accent.darkPrimary,
            onPrimary = accent.darkOnPrimary,
            primaryContainer = accent.darkPrimaryContainer,
            onPrimaryContainer = accent.darkOnPrimaryContainer,
            secondary = DarkTextSecondary,
            onSecondary = DarkBackground,
            secondaryContainer = DarkSurfaceElevated,
            onSecondaryContainer = DarkTextPrimary,
            tertiary = accent.darkPrimary,
            onTertiary = accent.darkOnPrimary,
            background = DarkBackground,
            onBackground = DarkTextPrimary,
            surface = DarkSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceElevated,
            onSurfaceVariant = DarkTextSecondary,
            surfaceContainerLowest = DarkBackground,
            surfaceContainerLow = DarkSurfaceSubtle,
            surfaceContainer = DarkSurface,
            surfaceContainerHigh = DarkSurfaceElevated,
            surfaceContainerHighest = DarkBorderSubtle,
            outline = DarkBorder,
            outlineVariant = DarkBorderSubtle,
            error = StatusDangerDark,
            onError = DarkTextPrimary,
            errorContainer = StatusDangerContainerDark,
            onErrorContainer = Color(0xFFF3B8B8)
        )
    } else {
        lightColorScheme(
            primary = accent.lightPrimary,
            onPrimary = accent.lightOnPrimary,
            primaryContainer = accent.lightPrimaryContainer,
            onPrimaryContainer = accent.lightOnPrimaryContainer,
            secondary = LightTextSecondary,
            onSecondary = LightSurface,
            secondaryContainer = LightSurfaceElevated,
            onSecondaryContainer = LightTextPrimary,
            tertiary = accent.lightPrimary,
            onTertiary = accent.lightOnPrimary,
            background = LightBackground,
            onBackground = LightTextPrimary,
            surface = LightSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSurfaceElevated,
            onSurfaceVariant = LightTextSecondary,
            surfaceContainerLowest = LightSurface,
            surfaceContainerLow = LightSurfaceSubtle,
            surfaceContainer = LightSurface,
            surfaceContainerHigh = LightSurfaceElevated,
            surfaceContainerHighest = LightBorderSubtle,
            outline = LightBorder,
            outlineVariant = LightBorderSubtle,
            error = StatusDangerLight,
            onError = LightSurface,
            errorContainer = StatusDangerContainerLight,
            onErrorContainer = Color(0xFF6B1E1E)
        )
    }

    val extended = if (darkTheme) {
        DevDeskExtendedColors(
            success = StatusSuccessDark,
            successContainer = StatusSuccessContainerDark,
            warning = StatusWarningDark,
            warningContainer = StatusWarningContainerDark,
            danger = StatusDangerDark,
            dangerContainer = StatusDangerContainerDark,
            subtleSurface = DarkSurfaceSubtle,
            borderSubtle = DarkBorderSubtle,
            textMuted = DarkTextMuted
        )
    } else {
        DevDeskExtendedColors(
            success = StatusSuccessLight,
            successContainer = StatusSuccessContainerLight,
            warning = StatusWarningLight,
            warningContainer = StatusWarningContainerLight,
            danger = StatusDangerLight,
            dangerContainer = StatusDangerContainerLight,
            subtleSurface = LightSurfaceSubtle,
            borderSubtle = LightBorderSubtle,
            textMuted = LightTextMuted
        )
    }

    CompositionLocalProvider(LocalDevDeskColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DevDeskTypography,
            shapes = DevDeskShapes,
            content = content
        )
    }
}
