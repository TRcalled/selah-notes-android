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
import kotlinx.serialization.Serializable

@Serializable
data class PreferencesSnapshot(
    val readingMode: String = ReadingMode.FOLLOW_SYSTEM.name,
    val surfaceLook: String = SurfaceLook.LIQUID_GLASS.name,
    val accentPreset: String = AccentPreset.WARM_SOFT_BLUE.name,
    val customHue: Float = 211f,
    val noteFont: String = AppFontChoice.SANS.name,
    val scriptureFont: String = AppFontChoice.EDITORIAL_SERIF.name,
    val gentleRevealEnabled: Boolean = true,
    val revealSpeed: String = RevealSpeed.GENTLE.name,
    val reduceMotionOverride: Boolean = false,
    val tidinessStyle: String = TidinessStyle.SERMON_OUTLINE.name,
    val showMetadataByDefault: Boolean = true,
    val autoFormatLive: Boolean = true,
    val autoNormalizeRefs: Boolean = true,
    val autoCallouts: Boolean = true,
    val preferredBlbTranslation: String = BlbTranslation.ESV.name,
    val devotionStreakCount: Int = 0,
    val lastDevotionDateIso: String = "",
    val userName: String = "",
    val churchOrGroup: String = "",
    val mentorName: String = ""
)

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
    val lastDevotionDateIso: String = "",
    // Local Profile & Mentor / Accountability Partner (100% offline, no account/server)
    val userName: String = "",
    val churchOrGroup: String = "",
    val mentorName: String = "",
    // Onboarding
    val onboardingCompleted: Boolean = false,
    // Opt-in Wi-Fi daily GitHub Releases Update Checker
    val updateCheckEnabled: Boolean = false,
    val lastUpdateCheckEpochMs: Long = 0L,
    val latestAvailableVersion: String = "",
    val latestReleaseNotes: String = "",
    val latestReleaseUrl: String = "",
    val latestApkUrl: String = "",
    val dismissedUpdateVersion: String = ""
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

    fun toSnapshot(): PreferencesSnapshot = PreferencesSnapshot(
        readingMode = readingMode.name,
        surfaceLook = surfaceLook.name,
        accentPreset = accentPreset.name,
        customHue = customHue,
        noteFont = noteFont.name,
        scriptureFont = scriptureFont.name,
        gentleRevealEnabled = gentleRevealEnabled,
        revealSpeed = revealSpeed.name,
        reduceMotionOverride = reduceMotionOverride,
        tidinessStyle = tidinessStyle.name,
        showMetadataByDefault = showMetadataByDefault,
        autoFormatLive = autoFormatLive,
        autoNormalizeRefs = autoNormalizeRefs,
        autoCallouts = autoCallouts,
        preferredBlbTranslation = preferredBlbTranslation.name,
        devotionStreakCount = devotionStreakCount,
        lastDevotionDateIso = lastDevotionDateIso,
        userName = userName,
        churchOrGroup = churchOrGroup,
        mentorName = mentorName
    )
}
