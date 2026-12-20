package com.trcalled.linknotes.core.theme

import androidx.compose.runtime.Immutable

enum class ReadingMode(val label: String) {
    FOLLOW_SYSTEM("Follow System"),
    WARM_PAPER("Warm Paper"),
    NIGHT_VELLUM("Night Vellum"),
    AMOLED("AMOLED Church")
}

enum class ResolvedReadingMode {
    WARM_PAPER,
    NIGHT_VELLUM,
    AMOLED
}

enum class AccentPreset(
    val label: String,
    val hue: Float,
    val saturation: Float
) {
    WARM_SOFT_BLUE("Warm Soft Blue", hue = 211f, saturation = 0.34f),
    SAGE_OLIVE("Sage Olive", hue = 118f, saturation = 0.24f),
    SOFT_TERRACOTTA("Soft Terracotta", hue = 16f, saturation = 0.42f),
    LAVENDER_MIST("Lavender Mist", hue = 258f, saturation = 0.28f),
    MUTED_AMBER("Muted Amber", hue = 36f, saturation = 0.46f),
    SLATE_TEAL("Slate Teal", hue = 186f, saturation = 0.32f),
    CUSTOM("Custom Hue", hue = 211f, saturation = 0.36f)
}

enum class AppFontChoice(
    val label: String,
    val subtitle: String
) {
    SANS("Sans", "Clean humanist sans-serif for notes"),
    EDITORIAL_SERIF("Editorial Serif", "Crisp serif for Scripture & headers"),
    READING_SERIF("Reading Serif", "Warm book serif for reflection"),
    CLEAN_MONO("Clean Mono", "Structured monospace for outlines")
}

@Immutable
data class ThemeSettings(
    val readingMode: ReadingMode = ReadingMode.FOLLOW_SYSTEM,
    val accentPreset: AccentPreset = AccentPreset.WARM_SOFT_BLUE,
    val customHue: Float = 211f,
    val noteFont: AppFontChoice = AppFontChoice.SANS,
    val scriptureFont: AppFontChoice = AppFontChoice.EDITORIAL_SERIF,
    val reduceMotionOverride: Boolean = false
)
