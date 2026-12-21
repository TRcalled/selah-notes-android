package com.trcalled.linknotes.core.theme

import androidx.compose.runtime.Immutable

enum class ReadingMode(val label: String, val description: String) {
    FOLLOW_SYSTEM("Match Phone", "Follows your phone's light or dark setting"),
    WARM_PAPER("Warm Paper", "Soft off-white for bright rooms"),
    NIGHT_VELLUM("Night Vellum", "Gentle charcoal for evening reading"),
    AMOLED("Dim Sanctuary", "True black to keep church halls calm and dark")
}

enum class ResolvedReadingMode {
    WARM_PAPER,
    NIGHT_VELLUM,
    AMOLED
}

enum class SurfaceLook(val label: String, val description: String) {
    SOFT_PAPER("Soft Paper", "Calm matte cards inspired by printed pages"),
    LIQUID_GLASS("Liquid Glass", "Frosted see-through depth with soft light edges")
}

enum class RevealSpeed(val label: String, val wordDelayMs: Long, val fadeDurationMs: Int) {
    GENTLE("Gentle", wordDelayMs = 85L, fadeDurationMs = 360),
    NORMAL("Normal", wordDelayMs = 45L, fadeDurationMs = 240),
    INSTANT("Instant", wordDelayMs = 0L, fadeDurationMs = 0)
}

enum class TidinessStyle(
    val label: String,
    val description: String,
    val showMetadataByDefault: Boolean,
    val autoFormatLive: Boolean,
    val autoNormalizeRefs: Boolean,
    val autoCallouts: Boolean
) {
    RELAXED(
        label = "Relaxed",
        description = "Open blank page — write freely with minimal prompts",
        showMetadataByDefault = false,
        autoFormatLive = false,
        autoNormalizeRefs = true,
        autoCallouts = true
    ),
    SERMON_OUTLINE(
        label = "Sermon Outline",
        description = "Keeps speaker, passage, and takeaways tidy as you type",
        showMetadataByDefault = true,
        autoFormatLive = true,
        autoNormalizeRefs = true,
        autoCallouts = true
    ),
    BIBLE_SCHOOL(
        label = "Bible School",
        description = "Full header, structured sections, and crisp verse cleanup",
        showMetadataByDefault = true,
        autoFormatLive = true,
        autoNormalizeRefs = true,
        autoCallouts = true
    )
}

enum class BlbTranslation(val code: String, val label: String) {
    ESV("esv", "ESV"),
    KJV("kjv", "KJV"),
    NKJV("nkjv", "NKJV"),
    NASB20("nasb20", "NASB 2020"),
    NLT("nlt", "NLT"),
    NIV("niv", "NIV"),
    CSB("csb", "CSB")
}

enum class AccentPreset(
    val label: String,
    val hue: Float,
    val saturation: Float
) {
    MUTED_PURPLE("Muted Purple", hue = 256f, saturation = 0.28f),
    WARM_SOFT_BLUE("Warm Soft Blue", hue = 211f, saturation = 0.34f),
    SAGE_OLIVE("Sage Olive", hue = 118f, saturation = 0.24f),
    SOFT_TERRACOTTA("Soft Terracotta", hue = 16f, saturation = 0.42f),
    LAVENDER_MIST("Lavender Mist", hue = 258f, saturation = 0.28f),
    MUTED_AMBER("Muted Amber", hue = 36f, saturation = 0.46f),
    SLATE_TEAL("Slate Teal", hue = 186f, saturation = 0.32f),
    CUSTOM("Custom Color", hue = 256f, saturation = 0.36f)
}

enum class AppFontChoice(
    val label: String,
    val subtitle: String
) {
    SANS("Clean Sans", "Crisp and easy to scan during live sermons"),
    EDITORIAL_SERIF("Editorial Serif", "Graceful book lettering for Scripture and titles"),
    READING_SERIF("Reading Serif", "Warm printed feel for slow devotion reading"),
    CLEAN_MONO("Notebook Mono", "Even spacing for structured teaching outlines")
}

@Immutable
data class ThemeSettings(
    val readingMode: ReadingMode = ReadingMode.NIGHT_VELLUM,
    val surfaceLook: SurfaceLook = SurfaceLook.SOFT_PAPER,
    val accentPreset: AccentPreset = AccentPreset.MUTED_PURPLE,
    val customHue: Float = 256f,
    val noteFont: AppFontChoice = AppFontChoice.SANS,
    val scriptureFont: AppFontChoice = AppFontChoice.READING_SERIF,
    val reduceMotionOverride: Boolean = false
)
