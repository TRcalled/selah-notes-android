package com.trcalled.linknotes.core.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

class AccentColorResolverTest {

    private val backgrounds = mapOf(
        ResolvedReadingMode.WARM_PAPER to Color(0xFFFAF7F2),
        ResolvedReadingMode.NIGHT_VELLUM to Color(0xFF17191E),
        ResolvedReadingMode.AMOLED to Color(0xFF000000)
    )

    @Test
    fun allPresetsMaintainReadableContrastAcrossAllReadingModes() {
        for ((mode, bg) in backgrounds) {
            for (preset in AccentPreset.entries) {
                val palette = AccentColorResolver.resolve(
                    preset = preset,
                    customHue = 211f,
                    mode = mode,
                    background = bg
                )

                val onAccentContrast = AccentColorResolver.contrastRatio(palette.accent, palette.onAccent)
                val accentOnBgContrast = AccentColorResolver.contrastRatio(palette.accent, bg)
                val containerContrast = AccentColorResolver.contrastRatio(
                    palette.accentContainer,
                    palette.onAccentContainer
                )
                val accentTextContrast = AccentColorResolver.contrastRatio(palette.accentText, bg)

                assertTrue(
                    "onAccent contrast too low for $preset in $mode: $onAccentContrast",
                    onAccentContrast >= 4.5
                )
                assertTrue(
                    "accent vs background contrast too low for $preset in $mode: $accentOnBgContrast",
                    accentOnBgContrast >= 3.0
                )
                assertTrue(
                    "container text contrast too low for $preset in $mode: $containerContrast",
                    containerContrast >= 4.5
                )
                assertTrue(
                    "accentText contrast too low for $preset in $mode: $accentTextContrast",
                    accentTextContrast >= 4.5
                )
            }
        }
    }

    @Test
    fun customHueSweepAlwaysClampsContrastAcrossFullSpectrum() {
        for ((mode, bg) in backgrounds) {
            for (hue in 0 until 360 step 15) {
                val palette = AccentColorResolver.resolve(
                    preset = AccentPreset.CUSTOM,
                    customHue = hue.toFloat(),
                    mode = mode,
                    background = bg
                )

                val onAccentContrast = AccentColorResolver.contrastRatio(palette.accent, palette.onAccent)
                val accentTextContrast = AccentColorResolver.contrastRatio(palette.accentText, bg)
                val containerContrast = AccentColorResolver.contrastRatio(
                    palette.accentContainer,
                    palette.onAccentContainer
                )

                assertTrue("Hue $hue in $mode failed onAccent contrast: $onAccentContrast", onAccentContrast >= 4.5)
                assertTrue("Hue $hue in $mode failed accentText contrast: $accentTextContrast", accentTextContrast >= 4.5)
                assertTrue("Hue $hue in $mode failed container contrast: $containerContrast", containerContrast >= 4.5)
            }
        }
    }
}
