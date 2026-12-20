package com.trcalled.linknotes.core.bible

import androidx.compose.runtime.Immutable

@Immutable
data class DetectedVerse(
    val rawText: String,
    val normalizedText: String,
    val book: BibleBook,
    val chapter: Int,
    val verseStart: Int? = null,
    val verseEnd: Int? = null,
    val isTagalog: Boolean = false,
    val startIndex: Int = 0,
    val endIndex: Int = 0
) {
    val canonicalDisplay: String
        get() = formatReference(
            bookName = book.canonicalEnglish,
            chapter = chapter,
            verseStart = verseStart,
            verseEnd = verseEnd
        )
}

fun formatReference(
    bookName: String,
    chapter: Int,
    verseStart: Int?,
    verseEnd: Int?
): String = buildString {
    append(bookName)
    append(' ')
    append(chapter)
    if (verseStart != null) {
        append(':')
        append(verseStart)
        if (verseEnd != null && verseEnd != verseStart) {
            append('–')
            append(verseEnd)
        }
    }
}

/**
 * Bilingual English & Tagalog Scripture reference detector.
 * Recognizes standard refs (e.g., "John 3:16", "Awit 23:1-6", "1 Corinto 13:4–7")
 * and shorthand refs (e.g., "jn 3 16", "awit 23 1", "1 cor 13 4-7").
 */
object VerseDetector {

    private val aliasAlternation: String = BibleBookCatalog.sortedAliases
        .joinToString("|") { Regex.escape(it.alias).replace("\\ ", "\\s+") }

    /**
     * Matches:
     * Group 1: book alias (optional trailing dot)
     * Group 2: chapter (1..150)
     * Group 3: optional delimiter ':' or whitespace before verse (requires verse when using space!)
     * Group 4: optional verseStart
     * Group 5: optional verseEnd (supports '-', '–', '—')
     */
    private val verseRegex: Regex = Regex(
        pattern = "(?<![A-Za-z0-9])($aliasAlternation)\\.?\\s+(\\d{1,3})(?:\\s*([:])\\s*(\\d{1,3})(?:\\s*[-–—]\\s*(\\d{1,3}))?|\\s+(\\d{1,3})(?:\\s*[-–—]\\s*(\\d{1,3}))?)?(?![A-Za-z0-9])",
        option = RegexOption.IGNORE_CASE
    )

    // Short English words that can falsely appear before bare numbers (e.g., "is 10").
    // Require a ':' verse delimiter when these tiny aliases are used.
    private val strictColonAliases = setOf("is", "in", "am", "so", "ne", "pr", "re", "ti", "it", "he", "da", "la", "ru", "ex", "ac", "ro", "jm", "mr", "aw", "ef")

    fun detectAll(text: String): List<DetectedVerse> {
        if (text.isBlank()) return emptyList()
        val results = mutableListOf<DetectedVerse>()

        verseRegex.findAll(text).forEach { match ->
            val rawAlias = match.groupValues[1]
            val aliasKey = rawAlias.lowercase().replace(".", "").replace(Regex("\\s+"), " ")
            val entry = BibleBookCatalog.findAlias(aliasKey) ?: return@forEach

            val chapter = match.groupValues[2].toIntOrNull() ?: return@forEach
            if (chapter !in 1..150) return@forEach

            val hasColon = match.groupValues[3] == ":"
            val verseStart = (if (hasColon) match.groupValues[4] else match.groupValues[6]).toIntOrNull()
            val verseEnd = (if (hasColon) match.groupValues[5] else match.groupValues[7]).toIntOrNull()

            // Guard tiny ambiguous abbreviations unless they clearly use chapter:verse syntax.
            if (aliasKey in strictColonAliases && !hasColon) return@forEach

            // Guard bare chapter numbers after generic single words like "mark 2" or "acts 1"?
            // Keep explicit book names valid (e.g., "Psalm 46", "Awit 23", "Mateo 5"),
            // but require verse numbers when matched via 2-letter abbreviations.
            if (aliasKey.length <= 2 && verseStart == null) return@forEach

            // Validate verse bounds loosely (max Psalm 119 has 176 verses).
            if (verseStart != null && verseStart !in 1..176) return@forEach
            if (verseEnd != null && verseEnd !in 1..176) return@forEach

            // Special check: avoid matching shorthand "23 2026" as verse 2026 (already prevented by <=176).
            val rawBookName = rawAlias.trim()
            val preserveSinglePsalm = !entry.isTagalog &&
                entry.book.canonicalEnglish == "Psalms" &&
                (rawBookName.equals("psalm", ignoreCase = true) || rawBookName.equals("ps", ignoreCase = true))

            val displayBook = when {
                entry.isTagalog -> entry.book.tagalogName
                preserveSinglePsalm -> "Psalm"
                else -> entry.book.canonicalEnglish
            }

            val normalized = formatReference(
                bookName = displayBook,
                chapter = chapter,
                verseStart = verseStart,
                verseEnd = verseEnd
            )

            results += DetectedVerse(
                rawText = match.value,
                normalizedText = normalized,
                book = entry.book,
                chapter = chapter,
                verseStart = verseStart,
                verseEnd = verseEnd,
                isTagalog = entry.isTagalog,
                startIndex = match.range.first,
                endIndex = match.range.last + 1
            )
        }

        return results
    }

    fun detectFirst(reference: String): DetectedVerse? = detectAll(reference).firstOrNull()

    fun detectUniqueNormalized(text: String): List<DetectedVerse> {
        val seen = linkedSetOf<String>()
        return detectAll(text).filter { seen.add(it.normalizedText.lowercase()) }
    }

    fun extractCanonicalBooks(vararg texts: String): List<String> {
        val books = linkedSetOf<String>()
        texts.forEach { text ->
            detectAll(text).forEach { verse ->
                books += verse.book.canonicalEnglish
            }
        }
        return books.toList()
    }
}
