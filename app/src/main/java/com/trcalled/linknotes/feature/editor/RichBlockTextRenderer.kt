package com.trcalled.linknotes.feature.editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import com.trcalled.linknotes.core.richtext.HighlightTone
import com.trcalled.linknotes.core.richtext.RichSpan
import com.trcalled.linknotes.core.richtext.SpanStyleKind
import com.trcalled.linknotes.core.theme.LinkColors

/**
 * Resolves calm, accessible highlight tints tuned for Warm Paper, Night Vellum, and AMOLED modes.
 */
fun HighlightTone.resolveBackgroundColor(isDark: Boolean): Color = if (isDark) {
    when (this) {
        HighlightTone.WARM_AMBER -> Color(0x55C4963A)
        HighlightTone.SOFT_BLUE -> Color(0x555B8AB8)
        HighlightTone.SAGE -> Color(0x55628F6E)
        HighlightTone.ROSE -> Color(0x55AD6B78)
    }
} else {
    when (this) {
        HighlightTone.WARM_AMBER -> Color(0x66F6DF98)
        HighlightTone.SOFT_BLUE -> Color(0x66C7DDF0)
        HighlightTone.SAGE -> Color(0x66CCE0CF)
        HighlightTone.ROSE -> Color(0x66F0D0D5)
    }
}

fun HighlightTone.resolveSwatchColor(isDark: Boolean): Color = if (isDark) {
    when (this) {
        HighlightTone.WARM_AMBER -> Color(0xFFD6B15E)
        HighlightTone.SOFT_BLUE -> Color(0xFF83B1DB)
        HighlightTone.SAGE -> Color(0xFF83B390)
        HighlightTone.ROSE -> Color(0xFFD3929E)
    }
} else {
    when (this) {
        HighlightTone.WARM_AMBER -> Color(0xFFE7C568)
        HighlightTone.SOFT_BLUE -> Color(0xFF89B4D8)
        HighlightTone.SAGE -> Color(0xFF8DB493)
        HighlightTone.ROSE -> Color(0xFFD89AA4)
    }
}

/**
 * Builds a strict 1:1 AnnotatedString matching `text` character-for-character so
 * OffsetMapping.Identity is always exact and zero index crashes are possible.
 */
fun buildRichAnnotatedString(
    text: String,
    spans: List<RichSpan>,
    colors: LinkColors,
    isCheckedCheckbox: Boolean = false
): AnnotatedString = buildAnnotatedString {
    append(text)
    if (text.isEmpty()) return@buildAnnotatedString

    val safeLen = text.length
    val validSpans = spans.mapNotNull { it.clampedTo(safeLen) }

    // Apply base decorations per character range carefully so underline + strikethrough combine cleanly
    val boundaries = sortedSetOf(0, safeLen)
    validSpans.forEach {
        boundaries += it.start
        boundaries += it.end
    }
    val points = boundaries.toList()

    for (i in 0 until points.size - 1) {
        val start = points[i]
        val end = points[i + 1]
        if (start >= end) continue

        var hasBold = false
        var hasItalic = false
        var hasUnderline = false
        var hasStrike = isCheckedCheckbox
        var hasVerse = false
        var highlightTone: HighlightTone? = null

        for (span in validSpans) {
            if (span.start <= start && span.end >= end) {
                when (span.kind) {
                    SpanStyleKind.BOLD -> hasBold = true
                    SpanStyleKind.ITALIC -> hasItalic = true
                    SpanStyleKind.UNDERLINE -> hasUnderline = true
                    SpanStyleKind.STRIKETHROUGH -> hasStrike = true
                    SpanStyleKind.VERSE_REF -> hasVerse = true
                    SpanStyleKind.HIGHLIGHT -> highlightTone = span.highlight
                }
            }
        }

        if (!hasBold && !hasItalic && !hasUnderline && !hasStrike && !hasVerse && highlightTone == null) {
            continue
        }

        val decorations = buildList {
            if (hasUnderline || hasVerse) add(TextDecoration.Underline)
            if (hasStrike) add(TextDecoration.LineThrough)
        }
        val textDecoration = if (decorations.isEmpty()) null else TextDecoration.combine(decorations)

        addStyle(
            style = SpanStyle(
                fontWeight = if (hasBold) FontWeight.Bold else null,
                fontStyle = if (hasItalic) FontStyle.Italic else null,
                textDecoration = textDecoration,
                color = when {
                    isCheckedCheckbox -> colors.inkMuted
                    hasVerse -> colors.accentText
                    else -> Color.Unspecified
                },
                background = highlightTone?.resolveBackgroundColor(colors.isDark) ?: Color.Unspecified
            ),
            start = start,
            end = end
        )
    }
}

/**
 * Pure 1:1 VisualTransformation that injects rich SpanStyles without altering
 * character length or offsets (OffsetMapping.Identity).
 */
class RichSpanVisualTransformation(
    private val spans: List<RichSpan>,
    private val colors: LinkColors,
    private val isCheckedCheckbox: Boolean
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val styled = buildRichAnnotatedString(
            text = text.text,
            spans = spans,
            colors = colors,
            isCheckedCheckbox = isCheckedCheckbox
        )
        return TransformedText(styled, OffsetMapping.Identity)
    }
}
