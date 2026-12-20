package com.trcalled.linknotes.core.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Maps the 4 offline font choices to Compose built-in FontFamily fallbacks so no missing
 * @font/*.ttf resources are referenced while keeping distinct, eye-friendly editorial voices.
 */
fun AppFontChoice.toComposeFontFamily(): FontFamily = when (this) {
    AppFontChoice.SANS -> FontFamily.SansSerif
    AppFontChoice.EDITORIAL_SERIF -> FontFamily.Serif
    AppFontChoice.READING_SERIF -> FontFamily.Serif
    AppFontChoice.CLEAN_MONO -> FontFamily.Monospace
}

@Immutable
data class LinkTextStyles(
    val wordmark: TextStyle,
    val scriptureQuote: TextStyle,
    val scriptureReference: TextStyle,
    val noteBody: TextStyle,
    val cardTitle: TextStyle,
    val subtleLabel: TextStyle
)

fun buildLinkTypography(
    noteFont: AppFontChoice,
    scriptureFont: AppFontChoice
): Pair<Typography, LinkTextStyles> {
    val bodyFamily = noteFont.toComposeFontFamily()
    val scriptureFamily = scriptureFont.toComposeFontFamily()
    val isReadingSerif = noteFont == AppFontChoice.READING_SERIF

    val bodyLineHeight = if (isReadingSerif) 25.sp else 23.sp
    val bodyLetterSpacing = if (noteFont == AppFontChoice.CLEAN_MONO) 0.sp else 0.15.sp

    val materialTypography = Typography(
        headlineLarge = TextStyle(
            fontFamily = scriptureFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.2).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = scriptureFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 22.sp,
            lineHeight = 30.sp
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            lineHeight = 26.sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.1.sp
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
            lineHeight = 21.sp,
            letterSpacing = bodyLetterSpacing
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.2.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.3.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.4.sp
        )
    )

    val extended = LinkTextStyles(
        wordmark = TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            letterSpacing = 1.2.sp
        ),
        scriptureQuote = TextStyle(
            fontFamily = scriptureFamily,
            fontWeight = FontWeight.Normal,
            fontStyle = FontStyle.Italic,
            fontSize = 17.sp,
            lineHeight = 27.sp,
            letterSpacing = 0.15.sp
        ),
        scriptureReference = TextStyle(
            fontFamily = scriptureFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.3.sp
        ),
        noteBody = materialTypography.bodyLarge,
        cardTitle = materialTypography.titleMedium,
        subtleLabel = materialTypography.labelMedium
    )

    return materialTypography to extended
}
