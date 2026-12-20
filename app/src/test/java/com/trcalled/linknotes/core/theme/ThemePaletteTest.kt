package com.trcalled.linknotes.core.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePaletteTest {

    @Test
    fun amoledModeUsesTrueBlackBackground() {
        val colors = buildLinkColors(
            settings = ThemeSettings(readingMode = ReadingMode.AMOLED),
            systemInDarkTheme = false
        )
        assertEquals(ResolvedReadingMode.AMOLED, colors.resolvedMode)
        assertTrue(colors.isDark)
        assertEquals(Color(0xFF000000), colors.background)
    }

    @Test
    fun followSystemResolvesWarmPaperInLightAndNightVellumInDark() {
        val lightColors = buildLinkColors(
            settings = ThemeSettings(readingMode = ReadingMode.FOLLOW_SYSTEM),
            systemInDarkTheme = false
        )
        assertEquals(ResolvedReadingMode.WARM_PAPER, lightColors.resolvedMode)
        assertFalse(lightColors.isDark)

        val darkColors = buildLinkColors(
            settings = ThemeSettings(readingMode = ReadingMode.FOLLOW_SYSTEM),
            systemInDarkTheme = true
        )
        assertEquals(ResolvedReadingMode.NIGHT_VELLUM, darkColors.resolvedMode)
        assertTrue(darkColors.isDark)
    }

    @Test
    fun allFourFontChoicesResolveToBuiltInComposeFontFamilies() {
        assertEquals(FontFamily.SansSerif, AppFontChoice.SANS.toComposeFontFamily())
        assertEquals(FontFamily.Serif, AppFontChoice.EDITORIAL_SERIF.toComposeFontFamily())
        assertEquals(FontFamily.Serif, AppFontChoice.READING_SERIF.toComposeFontFamily())
        assertEquals(FontFamily.Monospace, AppFontChoice.CLEAN_MONO.toComposeFontFamily())
    }
}
