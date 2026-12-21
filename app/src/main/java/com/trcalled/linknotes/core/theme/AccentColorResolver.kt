package com.trcalled.linknotes.core.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

data class ResolvedAccentPalette(
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val accentText: Color
)

/**
 * Resolves calm, contrast-clamped accent palettes for Warm Paper, Night Vellum, and AMOLED modes.
 * Saturation is gently capped for calm sanctuary aesthetics, and lightness is iteratively adjusted
 * so accent surfaces and text maintain readable contrast ratios.
 */
object AccentColorResolver {

    private const val MIN_ON_ACCENT_CONTRAST = 4.5
    private const val MIN_ACCENT_ON_BG_CONTRAST = 3.0
    private const val MIN_TEXT_ON_BG_CONTRAST = 4.5

    fun resolve(
        preset: AccentPreset,
        customHue: Float,
        mode: ResolvedReadingMode,
        background: Color
    ): ResolvedAccentPalette {
        // Exact tokens from DESIGN.md for default Muted Purple and Warm Soft Blue
        if (preset == AccentPreset.MUTED_PURPLE) {
            return when (mode) {
                ResolvedReadingMode.WARM_PAPER -> ResolvedAccentPalette(
                    accent = Color(0xFF695A99),
                    onAccent = Color(0xFFFAF7F2),
                    accentContainer = Color(0xFFECE9F6),
                    onAccentContainer = Color(0xFF3E3461),
                    accentText = Color(0xFF5A4C86)
                )
                ResolvedReadingMode.NIGHT_VELLUM -> ResolvedAccentPalette(
                    accent = Color(0xFF988AC4),
                    onAccent = Color(0xFF0C101B),
                    accentContainer = Color(0xFF211E36),
                    onAccentContainer = Color(0xFFD5CDF0),
                    accentText = Color(0xFFB3A6DB)
                )
                ResolvedReadingMode.AMOLED -> ResolvedAccentPalette(
                    accent = Color(0xFF988AC4),
                    onAccent = Color(0xFF000000),
                    accentContainer = Color(0xFF1A172B),
                    onAccentContainer = Color(0xFFD5CDF0),
                    accentText = Color(0xFFB3A6DB)
                )
            }
        }
        if (preset == AccentPreset.WARM_SOFT_BLUE) {
            return when (mode) {
                ResolvedReadingMode.WARM_PAPER -> ResolvedAccentPalette(
                    accent = Color(0xFF4B6E99),
                    onAccent = Color(0xFFFAF7F2),
                    accentContainer = Color(0xFFE6EEF7),
                    onAccentContainer = Color(0xFF29405E),
                    accentText = Color(0xFF3F6088)
                )
                ResolvedReadingMode.NIGHT_VELLUM -> ResolvedAccentPalette(
                    accent = Color(0xFF7597C2),
                    onAccent = Color(0xFF0C101B),
                    accentContainer = Color(0xFF1B263B),
                    onAccentContainer = Color(0xFFC6D8EE),
                    accentText = Color(0xFF94B2D8)
                )
                ResolvedReadingMode.AMOLED -> ResolvedAccentPalette(
                    accent = Color(0xFF7597C2),
                    onAccent = Color(0xFF000000),
                    accentContainer = Color(0xFF131B2A),
                    onAccentContainer = Color(0xFFC6D8EE),
                    accentText = Color(0xFF94B2D8)
                )
            }
        }

        val hue = if (preset == AccentPreset.CUSTOM) normalizeHue(customHue) else preset.hue
        val baseSat = if (preset == AccentPreset.CUSTOM) 0.36f else preset.saturation
        val isDark = mode != ResolvedReadingMode.WARM_PAPER

        // Clamp saturation softly so custom hues never look neon in dark sanctuary or paper modes.
        val clampedSat = if (isDark) baseSat.coerceIn(0.20f, 0.42f) else baseSat.coerceIn(0.22f, 0.46f)

        val initialAccentL = when (mode) {
            ResolvedReadingMode.WARM_PAPER -> 0.44f
            ResolvedReadingMode.NIGHT_VELLUM -> 0.66f
            ResolvedReadingMode.AMOLED -> 0.64f
        }

        val accent = clampAccentForBackgroundAndInk(
            hue = hue,
            saturation = clampedSat,
            initialLightness = initialAccentL,
            isDarkMode = isDark,
            background = background
        )

        val onAccent = pickBestOnColor(accent)

        val containerLightness = when (mode) {
            ResolvedReadingMode.WARM_PAPER -> 0.90f
            ResolvedReadingMode.NIGHT_VELLUM -> 0.25f
            ResolvedReadingMode.AMOLED -> 0.16f
        }
        val containerSat = (clampedSat * 0.72f).coerceIn(0.14f, 0.34f)
        val accentContainer = hslToColor(hue, containerSat, containerLightness)
        val onAccentContainer = clampTextColorOnSurface(
            hue = hue,
            saturation = (clampedSat * 0.80f).coerceIn(0.18f, 0.40f),
            isDarkSurface = isDark,
            surface = accentContainer
        )

        val accentText = clampTextColorOnSurface(
            hue = hue,
            saturation = clampedSat,
            isDarkSurface = isDark,
            surface = background
        )

        return ResolvedAccentPalette(
            accent = accent,
            onAccent = onAccent,
            accentContainer = accentContainer,
            onAccentContainer = onAccentContainer,
            accentText = accentText
        )
    }

    private fun clampAccentForBackgroundAndInk(
        hue: Float,
        saturation: Float,
        initialLightness: Float,
        isDarkMode: Boolean,
        background: Color
    ): Color {
        var lightness = initialLightness
        var candidate = hslToColor(hue, saturation, lightness)

        // Ensure accent stands out clearly against the reading background (>= 3.0:1).
        val step = if (isDarkMode) 0.02f else -0.02f
        repeat(20) {
            val bgContrast = contrastRatio(candidate, background)
            val ink = pickBestOnColor(candidate)
            val inkContrast = contrastRatio(candidate, ink)
            if (bgContrast >= MIN_ACCENT_ON_BG_CONTRAST && inkContrast >= MIN_ON_ACCENT_CONTRAST) {
                return candidate
            }
            lightness = (lightness + step).coerceIn(0.18f, 0.82f)
            candidate = hslToColor(hue, saturation, lightness)
        }
        return candidate
    }

    private fun clampTextColorOnSurface(
        hue: Float,
        saturation: Float,
        isDarkSurface: Boolean,
        surface: Color
    ): Color {
        var lightness = if (isDarkSurface) 0.78f else 0.30f
        val step = if (isDarkSurface) 0.02f else -0.02f
        var candidate = hslToColor(hue, saturation, lightness)
        repeat(20) {
            if (contrastRatio(candidate, surface) >= MIN_TEXT_ON_BG_CONTRAST) {
                return candidate
            }
            lightness = (lightness + step).coerceIn(0.12f, 0.94f)
            candidate = hslToColor(hue, saturation, lightness)
        }
        return candidate
    }

    private fun pickBestOnColor(background: Color): Color {
        val lightInk = Color(0xFFFAF7F2)
        val darkInk = Color(0xFF0C101B)
        return if (contrastRatio(background, lightInk) >= contrastRatio(background, darkInk)) {
            lightInk
        } else {
            darkInk
        }
    }

    fun normalizeHue(hue: Float): Float {
        val mod = hue % 360f
        return if (mod < 0f) mod + 360f else mod
    }

    fun hslToColor(hue: Float, saturation: Float, lightness: Float): Color {
        val h = normalizeHue(hue)
        val s = saturation.coerceIn(0f, 1f)
        val l = lightness.coerceIn(0f, 1f)

        val c = (1f - abs(2f * l - 1f)) * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = l - c / 2f

        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }

        return Color(
            red = (r1 + m).coerceIn(0f, 1f),
            green = (g1 + m).coerceIn(0f, 1f),
            blue = (b1 + m).coerceIn(0f, 1f),
            alpha = 1f
        )
    }

    fun relativeLuminance(color: Color): Double {
        fun linearize(channel: Float): Double {
            val c = channel.toDouble()
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        val r = linearize(color.red)
        val g = linearize(color.green)
        val b = linearize(color.blue)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    fun contrastRatio(first: Color, second: Color): Double {
        val l1 = relativeLuminance(first)
        val l2 = relativeLuminance(second)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }
}
