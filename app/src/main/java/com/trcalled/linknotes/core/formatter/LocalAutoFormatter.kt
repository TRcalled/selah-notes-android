package com.trcalled.linknotes.core.formatter

import com.trcalled.linknotes.core.bible.VerseDetector

data class FormatOptions(
    val normalizeVerseRefs: Boolean = true,
    val normalizeCallouts: Boolean = true,
    val cleanBulletsAndOutlines: Boolean = true,
    val collapseExtraBlankLines: Boolean = true
)

data class FormatResult(
    val formattedText: String,
    val refsFormatted: Int = 0,
    val calloutsFormatted: Int = 0,
    val linesTidied: Int = 0
) {
    val changed: Boolean get() = refsFormatted > 0 || calloutsFormatted > 0 || linesTidied > 0

    fun summaryMessage(): String {
        if (!changed) return "Already looking neat and tidy"
        val parts = buildList {
            if (refsFormatted > 0) add("$refsFormatted ${if (refsFormatted == 1) "verse" else "verses"}")
            if (calloutsFormatted > 0) add("$calloutsFormatted ${if (calloutsFormatted == 1) "takeaway" else "takeaways"}")
            if (linesTidied > 0) add("$linesTidied ${if (linesTidied == 1) "line" else "lines"}")
        }
        return "Tidied ${parts.joinToString(" · ")}"
    }
}

/**
 * 100% offline local auto-formatter that normalizes English & Tagalog shorthand
 * Scripture references, takeaway prefixes, bullets, and numbered outline spacing.
 */
object LocalAutoFormatter {

    private val rawCalloutRegex = Regex("^(\\s*)(?:>>|»|->)\\s*(.*)$")
    private val rawBulletRegex = Regex("^(\\s*)[-*]\\s+(.*)$")
    private val messyBulletSpacingRegex = Regex("^(\\s*)•\\s{2,}(.*)$")
    private val messyNumberRegex = Regex("^(\\s*)(\\d+)[.)]\\s+(.*)$")
    private val romanNumeralRegex = Regex("^(\\s*)([ivxIVX]+)\\.\\s+(.*)$")
    private val trailingSpacesRegex = Regex("[ \\t]+$")
    private val tripleBlankLinesRegex = Regex("\\n{3,}")

    fun format(input: String, options: FormatOptions = FormatOptions()): FormatResult {
        if (input.isEmpty()) return FormatResult(input)

        var refsFormatted = 0
        var calloutsFormatted = 0
        var linesTidied = 0

        val normalizedNewlines = input.replace("\r\n", "\n")
        val lines = normalizedNewlines.split("\n").toMutableList()

        for (i in lines.indices) {
            var line = lines[i]
            val originalLine = line

            // Strip trailing whitespace
            val trimmedRight = trailingSpacesRegex.replace(line, "")
            if (trimmedRight != line) {
                line = trimmedRight
            }

            var calloutChangedThisLine = false
            if (options.normalizeCallouts) {
                val calloutMatch = rawCalloutRegex.matchEntire(line)
                if (calloutMatch != null) {
                    val indent = calloutMatch.groupValues[1]
                    val content = calloutMatch.groupValues[2].trimStart()
                    val candidate = "${indent}>> $content"
                    if (candidate != line) {
                        line = candidate
                        calloutsFormatted++
                        calloutChangedThisLine = true
                    } else if (!originalLine.startsWith("${indent}>> ")) {
                        calloutsFormatted++
                        calloutChangedThisLine = true
                    }
                }
            }

            if (options.cleanBulletsAndOutlines) {
                val bulletMatch = rawBulletRegex.matchEntire(line)
                if (bulletMatch != null) {
                    val indent = bulletMatch.groupValues[1]
                    val content = bulletMatch.groupValues[2].trimStart()
                    line = "$indent• $content"
                } else {
                    val messyBullet = messyBulletSpacingRegex.matchEntire(line)
                    if (messyBullet != null) {
                        line = "${messyBullet.groupValues[1]}• ${messyBullet.groupValues[2]}"
                    }
                }

                val numMatch = messyNumberRegex.matchEntire(line)
                if (numMatch != null) {
                    val indent = numMatch.groupValues[1]
                    val num = numMatch.groupValues[2]
                    val content = numMatch.groupValues[3].trimStart()
                    line = "$indent$num. $content"
                }

                val romanMatch = romanNumeralRegex.matchEntire(line)
                if (romanMatch != null) {
                    val indent = romanMatch.groupValues[1]
                    val roman = romanMatch.groupValues[2].uppercase()
                    val content = romanMatch.groupValues[3].trimStart()
                    line = "$indent$roman. $content"
                }
            }

            if (line != originalLine && !calloutChangedThisLine) {
                linesTidied++
            }
            lines[i] = line
        }

        var combined = lines.joinToString("\n")

        if (options.collapseExtraBlankLines) {
            val collapsed = tripleBlankLinesRegex.replace(combined, "\n\n")
            if (collapsed != combined) {
                combined = collapsed
                linesTidied++
            }
        }

        if (options.normalizeVerseRefs) {
            val detected = VerseDetector.detectAll(combined)
            if (detected.isNotEmpty()) {
                val builder = StringBuilder(combined)
                // Apply replacements in reverse order so character offsets remain valid.
                detected.asReversed().forEach { verse ->
                    if (verse.rawText != verse.normalizedText) {
                        builder.replace(verse.startIndex, verse.endIndex, verse.normalizedText)
                        refsFormatted++
                    }
                }
                combined = builder.toString()
            }
        }

        return FormatResult(
            formattedText = combined,
            refsFormatted = refsFormatted,
            calloutsFormatted = calloutsFormatted,
            linesTidied = linesTidied
        )
    }

    /**
     * Handles smart bullet / numbered list continuation when the user inserts a newline.
     * Returns pair of (updatedText, newCursorPosition) if a continuation was applied, or null otherwise.
     */
    fun applySmartNewline(
        oldText: String,
        newText: String,
        newCursor: Int
    ): Pair<String, Int>? {
        if (newText.length != oldText.length + 1) return null
        if (newCursor <= 0 || newCursor > newText.length) return null
        if (newText[newCursor - 1] != '\n') return null

        val prevLineStart = newText.lastIndexOf('\n', startIndex = (newCursor - 2).coerceAtLeast(0))
            .let { if (it < 0) 0 else it + 1 }
        if (prevLineStart >= newCursor) return null
        val prevLine = newText.substring(prevLineStart, newCursor - 1)

        // Bullet continuation or exit on empty bullet
        val bulletPrefixMatch = Regex("^(\\s*• )(.*)$").matchEntire(prevLine)
        if (bulletPrefixMatch != null) {
            val prefix = bulletPrefixMatch.groupValues[1]
            val content = bulletPrefixMatch.groupValues[2]
            return if (content.isBlank()) {
                val updated = newText.removeRange(prevLineStart, newCursor)
                updated to prevLineStart
            } else {
                val updated = newText.substring(0, newCursor) + prefix + newText.substring(newCursor)
                updated to (newCursor + prefix.length)
            }
        }

        // Numbered outline continuation or exit on empty number
        val numberPrefixMatch = Regex("^(\\s*)(\\d+)\\. (.*)$").matchEntire(prevLine)
        if (numberPrefixMatch != null) {
            val indent = numberPrefixMatch.groupValues[1]
            val currentNum = numberPrefixMatch.groupValues[2].toIntOrNull() ?: return null
            val content = numberPrefixMatch.groupValues[3]
            return if (content.isBlank()) {
                val updated = newText.removeRange(prevLineStart, newCursor)
                updated to prevLineStart
            } else {
                val nextPrefix = "$indent${currentNum + 1}. "
                val updated = newText.substring(0, newCursor) + nextPrefix + newText.substring(newCursor)
                updated to (newCursor + nextPrefix.length)
            }
        }

        return null
    }
}
