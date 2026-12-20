package com.trcalled.linknotes.core.theme

import androidx.compose.ui.graphics.Color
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
    fun allFourFontChoicesResolveToDistinctBundledFontFamilies() {
        assertEquals(PlusJakartaSansFontFamily, AppFontChoice.SANS.toComposeFontFamily())
        assertEquals(NewsreaderFontFamily, AppFontChoice.EDITORIAL_SERIF.toComposeFontFamily())
        assertEquals(LiterataFontFamily, AppFontChoice.READING_SERIF.toComposeFontFamily())
        assertEquals(JetBrainsMonoFontFamily, AppFontChoice.CLEAN_MONO.toComposeFontFamily())
    }

    @Test
    fun darkModeTypographyAppliesOpticalLeadingCompensationAndCapsDisplayWeight() {
        val (lightType, lightExt) = buildLinkTypography(
            noteFont = AppFontChoice.SANS,
            scriptureFont = AppFontChoice.EDITORIAL_SERIF,
            isDark = false
        )
        val (darkType, darkExt) = buildLinkTypography(
            noteFont = AppFontChoice.SANS,
            scriptureFont = AppFontChoice.EDITORIAL_SERIF,
            isDark = true
        )

        assertEquals(lightType.bodyLarge.lineHeight.value + 1f, darkType.bodyLarge.lineHeight.value, 0.01f)
        assertEquals(lightExt.scriptureQuote.lineHeight.value + 1f, darkExt.scriptureQuote.lineHeight.value, 0.01f)
        assertTrue(darkType.headlineLarge.fontWeight!!.weight <= 600)
        assertTrue(darkType.headlineMedium.fontWeight!!.weight <= 600)
    }
}
