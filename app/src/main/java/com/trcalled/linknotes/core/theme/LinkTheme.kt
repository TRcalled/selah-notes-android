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
            surface = Color(0xFFF2EDE4)
            surfaceElevated = Color(0xFFFFFFFF)
            surfaceSubtle = Color(0xFFE8E1D5)
            glassSurface = Color(0xEBF2EDE4)
            glassSurfaceStrong = Color(0xF5FFFFFF)
            glassHighlight = Color(0x2EFFFFFF)
            glassEdgeShadow = Color(0x1A23201C)
            inkPrimary = Color(0xFF23201C)
            inkSecondary = Color(0xFF524C44)
            inkMuted = Color(0xFF7A7368)
            outlineSoft = Color(0x1423201C)
            floatingBarBackground = Color(0xEBFAF7F2)
            floatingBarBorder = Color(0x1423201C)
        }

        ResolvedReadingMode.NIGHT_VELLUM -> {
            isDark = true
            background = Color(0xFF0C101B)
            surface = Color(0xFF131927)
            surfaceElevated = Color(0xFF1A2234)
            surfaceSubtle = Color(0xFF222C42)
            glassSurface = Color(0xE6131927)
            glassSurfaceStrong = Color(0xF01A2234)
            glassHighlight = Color(0x14EFEBE3)
            glassEdgeShadow = Color(0x5504070E)
            inkPrimary = Color(0xFFEFEBE3)
            inkSecondary = Color(0xFFB8B3A8)
            inkMuted = Color(0xFF7F8699)
            outlineSoft = Color(0x14EFEBE3)
            floatingBarBackground = Color(0xE6121724)
            floatingBarBorder = Color(0x14EFEBE3)
        }

        ResolvedReadingMode.AMOLED -> {
            isDark = true
            background = Color(0xFF000000)
            surface = Color(0xFF0A0D14)
            surfaceElevated = Color(0xFF111622)
            surfaceSubtle = Color(0xFF171D2B)
            glassSurface = Color(0xEB0A0D14)
            glassSurfaceStrong = Color(0xF2111622)
            glassHighlight = Color(0x0DE5E1D8)
            glassEdgeShadow = Color(0x66000000)
            inkPrimary = Color(0xFFE5E1D8)
            inkSecondary = Color(0xFFADA99F)
            inkMuted = Color(0xFF767985)
            outlineSoft = Color(0x14E5E1D8)
            floatingBarBackground = Color(0xEB0A0D14)
            floatingBarBorder = Color(0x14E5E1D8)
        }
    }

    val accentPalette = AccentColorResolver.resolve(
        preset = settings.accentPreset,
        customHue = settings.customHue,
        mode = resolvedMode,
        background = background
    )

    // No colored glows per Unslop Pass 02 policy
    val warmGlow = Color.Transparent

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
