package com.trcalled.linknotes.core.data

import androidx.compose.runtime.Immutable
import com.trcalled.linknotes.core.theme.AccentPreset
import com.trcalled.linknotes.core.theme.AppFontChoice
import com.trcalled.linknotes.core.theme.BlbTranslation
import com.trcalled.linknotes.core.theme.ReadingMode
import com.trcalled.linknotes.core.theme.RevealSpeed
import com.trcalled.linknotes.core.theme.SurfaceLook
import com.trcalled.linknotes.core.theme.ThemeSettings
import com.trcalled.linknotes.core.theme.TidinessStyle

@Immutable
data class AppPreferences(
    val readingMode: ReadingMode = ReadingMode.FOLLOW_SYSTEM,
    val preDimMode: ReadingMode = ReadingMode.FOLLOW_SYSTEM,
    val surfaceLook: SurfaceLook = SurfaceLook.LIQUID_GLASS,
    val accentPreset: AccentPreset = AccentPreset.WARM_SOFT_BLUE,
    val customHue: Float = 211f,
    val noteFont: AppFontChoice = AppFontChoice.SANS,
    val scriptureFont: AppFontChoice = AppFontChoice.EDITORIAL_SERIF,
    val gentleRevealEnabled: Boolean = true,
    val revealSpeed: RevealSpeed = RevealSpeed.GENTLE,
    val reduceMotionOverride: Boolean = false,
    val tidinessStyle: TidinessStyle = TidinessStyle.SERMON_OUTLINE,
    val showMetadataByDefault: Boolean = true,
    val autoFormatLive: Boolean = true,
    val autoNormalizeRefs: Boolean = true,
    val autoCallouts: Boolean = true,
    val preferredBlbTranslation: BlbTranslation = BlbTranslation.ESV,
    val devotionStreakCount: Int = 0,
    val lastDevotionDateIso: String = ""
) {
    fun toThemeSettings(): ThemeSettings = ThemeSettings(
        readingMode = readingMode,
        surfaceLook = surfaceLook,
        accentPreset = accentPreset,
        customHue = customHue,
        noteFont = noteFont,
        scriptureFont = scriptureFont,
        reduceMotionOverride = reduceMotionOverride
    )
}
