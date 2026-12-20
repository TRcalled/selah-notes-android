package com.trcalled.linknotes.core.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val READING_MEASURE_MAX_WIDTH = 640.dp

@Immutable
data class LinkColors(
    val resolvedMode: ResolvedReadingMode,
    val surfaceLook: SurfaceLook,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassHighlight: Color,
    val glassEdgeShadow: Color,
    val warmGlow: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val outlineSoft: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val accentText: Color,
    val floatingBarBackground: Color,
    val floatingBarBorder: Color
) {
    val isGlass: Boolean get() = surfaceLook == SurfaceLook.LIQUID_GLASS
}

fun buildLinkColors(
    settings: ThemeSettings,
    systemInDarkTheme: Boolean
): LinkColors {
    val resolvedMode = when (settings.readingMode) {
        ReadingMode.FOLLOW_SYSTEM -> if (systemInDarkTheme) ResolvedReadingMode.NIGHT_VELLUM else ResolvedReadingMode.WARM_PAPER
        ReadingMode.WARM_PAPER -> ResolvedReadingMode.WARM_PAPER
        ReadingMode.NIGHT_VELLUM -> ResolvedReadingMode.NIGHT_VELLUM
        ReadingMode.AMOLED -> ResolvedReadingMode.AMOLED
    }

    val background: Color
    val surface: Color
    val surfaceElevated: Color
    val surfaceSubtle: Color
    val glassSurface: Color
    val glassSurfaceStrong: Color
    val glassHighlight: Color
    val glassEdgeShadow: Color
    val inkPrimary: Color
    val inkSecondary: Color
    val inkMuted: Color
    val outlineSoft: Color
    val floatingBarBackground: Color
    val floatingBarBorder: Color
    val isDark: Boolean

    val isGlass = settings.surfaceLook == SurfaceLook.LIQUID_GLASS

    when (resolvedMode) {
        ResolvedReadingMode.WARM_PAPER -> {
            isDark = false
            background = Color(0xFFFAF7F2)
            surface = Color(0xFFF3EEE5)
            surfaceElevated = Color(0xFFFFFFFF)
            surfaceSubtle = Color(0xFFEBE4D8)
            glassSurface = Color(0xCCFFFDF9)
            glassSurfaceStrong = Color(0xE0FFFFFF)
            glassHighlight = Color(0x2EFFFFFF)
            glassEdgeShadow = Color(0x185E5548)
            inkPrimary = Color(0xFF23201C)
            inkSecondary = Color(0xFF4F4942)
            inkMuted = Color(0xFF797167)
            outlineSoft = Color(0xFFE2D9CA)
            floatingBarBackground = if (isGlass) Color(0xDBFFFDF9) else Color(0xF5FFFFFF)
            floatingBarBorder = if (isGlass) Color(0x8FFFFFFF) else Color(0xFFE3DACB)
        }

        ResolvedReadingMode.NIGHT_VELLUM -> {
            isDark = true
            background = Color(0xFF17191E)
            surface = Color(0xFF20232A)
            surfaceElevated = Color(0xFF272B33)
            surfaceSubtle = Color(0xFF2E333D)
            glassSurface = Color(0xBA232730)
            glassSurfaceStrong = Color(0xD42A2F3A)
            glassHighlight = Color(0x1AFFFFFF)
            glassEdgeShadow = Color(0x38000000)
            inkPrimary = Color(0xFFEBE7DF)
            inkSecondary = Color(0xFFC4BFB5)
            inkMuted = Color(0xFF938F86)
            outlineSoft = Color(0xFF343A45)
            floatingBarBackground = if (isGlass) Color(0xCF22262F) else Color(0xF2242830)
            floatingBarBorder = if (isGlass) Color(0x24FFFFFF) else Color(0xFF373D49)
        }

        ResolvedReadingMode.AMOLED -> {
            isDark = true
            background = Color(0xFF000000)
            surface = Color(0xFF0B0D12)
            surfaceElevated = Color(0xFF12151C)
            surfaceSubtle = Color(0xFF181C24)
            glassSurface = Color(0xDB0B0D12)
            glassSurfaceStrong = Color(0xEB0E1117)
            glassHighlight = Color(0x0AFFFFFF)
            glassEdgeShadow = Color(0x55000000)
            inkPrimary = Color(0xFFE5E1D8)
            inkSecondary = Color(0xFFB5B1A8)
            inkMuted = Color(0xFF7D7B74)
            outlineSoft = Color(0xFF22252D)
            floatingBarBackground = if (isGlass) Color(0xDB0B0D12) else Color(0xF50B0D12)
            floatingBarBorder = if (isGlass) Color(0x17FFFFFF) else Color(0xFF22252D)
        }
    }

    val accentPalette = AccentColorResolver.resolve(
        preset = settings.accentPreset,
        customHue = settings.customHue,
        mode = resolvedMode,
        background = background
    )

    val warmGlow = when (resolvedMode) {
        ResolvedReadingMode.WARM_PAPER -> accentPalette.accent.copy(alpha = 0.22f)
        ResolvedReadingMode.NIGHT_VELLUM -> accentPalette.accent.copy(alpha = 0.28f)
        ResolvedReadingMode.AMOLED -> accentPalette.accent.copy(alpha = 0.20f)
    }

    return LinkColors(
        resolvedMode = resolvedMode,
        surfaceLook = settings.surfaceLook,
        isDark = isDark,
        background = background,
        surface = surface,
        surfaceElevated = surfaceElevated,
        surfaceSubtle = surfaceSubtle,
        glassSurface = glassSurface,
        glassSurfaceStrong = glassSurfaceStrong,
        glassHighlight = glassHighlight,
        glassEdgeShadow = glassEdgeShadow,
        warmGlow = warmGlow,
        inkPrimary = inkPrimary,
        inkSecondary = inkSecondary,
        inkMuted = inkMuted,
        outlineSoft = outlineSoft,
        accent = accentPalette.accent,
        onAccent = accentPalette.onAccent,
        accentContainer = accentPalette.accentContainer,
        onAccentContainer = accentPalette.onAccentContainer,
        accentText = accentPalette.accentText,
        floatingBarBackground = floatingBarBackground,
        floatingBarBorder = floatingBarBorder
    )
}

private fun LinkColors.toMaterialColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accentContainer,
            onPrimaryContainer = onAccentContainer,
            secondary = accentText,
            onSecondary = background,
            secondaryContainer = surfaceSubtle,
            onSecondaryContainer = inkPrimary,
            background = background,
            onBackground = inkPrimary,
            surface = surface,
            onSurface = inkPrimary,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = inkSecondary,
            outline = outlineSoft
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accentContainer,
            onPrimaryContainer = onAccentContainer,
            secondary = accentText,
            onSecondary = surfaceElevated,
            secondaryContainer = surfaceSubtle,
            onSecondaryContainer = inkPrimary,
            background = background,
            onBackground = inkPrimary,
            surface = surface,
            onSurface = inkPrimary,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = inkSecondary,
            outline = outlineSoft
        )
    }
}

val LocalLinkColors = staticCompositionLocalOf<LinkColors> {
    error("LocalLinkColors must be provided within LinkNotesTheme")
}

val LocalLinkTextStyles = staticCompositionLocalOf<LinkTextStyles> {
    error("LocalLinkTextStyles must be provided within LinkNotesTheme")
}

val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun LinkNotesTheme(
    settings: ThemeSettings,
    reduceMotion: Boolean,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val linkColors = remember(settings, systemDark) {
        buildLinkColors(settings = settings, systemInDarkTheme = systemDark)
    }
    val (typography, extendedStyles) = remember(settings.noteFont, settings.scriptureFont, linkColors.isDark) {
        buildLinkTypography(
            noteFont = settings.noteFont,
            scriptureFont = settings.scriptureFont,
            isDark = linkColors.isDark
        )
    }
    val colorScheme = remember(linkColors) { linkColors.toMaterialColorScheme() }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !linkColors.isDark
            controller.isAppearanceLightNavigationBars = !linkColors.isDark
        }
    }

    CompositionLocalProvider(
        LocalLinkColors provides linkColors,
        LocalLinkTextStyles provides extendedStyles,
        LocalReduceMotion provides reduceMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
