package com.trcalled.linknotes.core.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.R

/**
 * Bundled SIL Open Font License (OFL) font families stored locally in res/font/
 * for 100% offline deterministic editorial rendering — zero system font fallbacks.
 */
val NewsreaderFontFamily = FontFamily(
    Font(R.font.newsreader_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.newsreader_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.newsreader_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.newsreader_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.newsreader_medium_italic, FontWeight.Medium, FontStyle.Italic)
)

val LiterataFontFamily = FontFamily(
    Font(R.font.literata_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.literata_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.literata_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.literata_italic, FontWeight.Normal, FontStyle.Italic)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.plus_jakarta_sans_italic, FontWeight.Normal, FontStyle.Italic)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold, FontStyle.Normal)
)

fun AppFontChoice.toComposeFontFamily(): FontFamily = when (this) {
    AppFontChoice.SANS -> PlusJakartaSansFontFamily
    AppFontChoice.EDITORIAL_SERIF -> NewsreaderFontFamily
    AppFontChoice.READING_SERIF -> LiterataFontFamily
    AppFontChoice.CLEAN_MONO -> JetBrainsMonoFontFamily
}

@Immutable
data class LinkTextStyles(
    val wordmark: TextStyle,
    val scriptureQuote: TextStyle,
    val scriptureReference: TextStyle,
    val noteBody: TextStyle,
    val cardTitle: TextStyle,
    val subtleLabel: TextStyle,
    val editorialKicker: TextStyle,
    val monoMeta: TextStyle
)

/**
 * Editorial type scale with dark-mode optical compensation (+1sp leading, +0.08sp tracking
 * on NIGHT_VELLUM and AMOLED to prevent halation; display headings capped at Medium–SemiBold).
 */
fun buildLinkTypography(
    noteFont: AppFontChoice,
    scriptureFont: AppFontChoice,
    isDark: Boolean = false
): Pair<Typography, LinkTextStyles> {
    val bodyFamily = noteFont.toComposeFontFamily()
    val scriptureFamily = scriptureFont.toComposeFontFamily()
    val isReadingSerif = noteFont == AppFontChoice.READING_SERIF

    val darkLeadingBoost = if (isDark) 1f else 0f
    val darkTrackingBoost = if (isDark) 0.08f else 0f

    val baseBodyLineHeight = if (isReadingSerif) 26f else 24f
    val bodyLineHeight = (baseBodyLineHeight + darkLeadingBoost).sp
    val bodyLetterSpacing = ((if (noteFont == AppFontChoice.CLEAN_MONO) 0f else 0.1f) + darkTrackingBoost).sp
    val secondaryLetterSpacing = ((if (noteFont == AppFontChoice.CLEAN_MONO) 0f else 0.15f) + darkTrackingBoost).sp

    val materialTypography = Typography(
        headlineLarge = TextStyle(
            fontFamily = NewsreaderFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            letterSpacing = (-0.3).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = NewsreaderFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 23.sp,
            lineHeight = 30.sp,
            letterSpacing = (-0.2).sp
        ),
        titleLarge = TextStyle(
            fontFamily = NewsreaderFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            letterSpacing = (-0.15).sp
        ),
        titleMedium = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.5.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.05.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = bodyLineHeight,
            letterSpacing = bodyLetterSpacing
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = (21f + darkLeadingBoost).sp,
            letterSpacing = secondaryLetterSpacing
        ),
        labelLarge = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.sp
        ),
        labelMedium = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.1.sp,
            fontFeatureSettings = "tnum"
        ),
        labelSmall = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.1.sp,
            fontFeatureSettings = "tnum"
        )
    )

    val extended = LinkTextStyles(
        wordmark = TextStyle(
            fontFamily = NewsreaderFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 25.sp,
            lineHeight = 28.sp,
            letterSpacing = 1.4.sp
        ),
        scriptureQuote = TextStyle(
            fontFamily = scriptureFamily,
            fontWeight = FontWeight.Normal,
            fontStyle = FontStyle.Normal,
            fontSize = 17.sp,
            lineHeight = (27f + darkLeadingBoost).sp,
            letterSpacing = (0.1f + darkTrackingBoost).sp
        ),
        scriptureReference = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.1.sp,
            fontFeatureSettings = "tnum"
        ),
        noteBody = materialTypography.bodyLarge,
        cardTitle = materialTypography.titleMedium,
        subtleLabel = materialTypography.labelMedium,
        editorialKicker = TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.1.sp
        ),
        monoMeta = TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = "tnum"
        )
    )

    return materialTypography to extended
}
