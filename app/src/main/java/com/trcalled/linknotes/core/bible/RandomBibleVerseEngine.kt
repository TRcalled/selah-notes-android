package com.trcalled.linknotes.core.bible

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.random.Random

@Immutable
@Serializable
data class RandomBibleVerse(
    val bookId: String,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val reference: String,
    val text: String,
    val translation: String = "BSB"
)

@Immutable
data class BibleBookRef(
    val id: String,
    val name: String,
    val numberOfChapters: Int
)

@Serializable
data class HelloAoTranslation(
    val id: String = "",
    val shortName: String = "",
    val name: String = ""
)

@Serializable
data class HelloAoBook(
    val id: String = "",
    val name: String = "",
    val commonName: String = "",
    val numberOfChapters: Int = 0
)

@Serializable
data class HelloAoContentElement(
    val type: String = "",
    val number: Int? = null,
    val text: String = ""
)

@Serializable
data class HelloAoChapter(
    val number: Int = 0,
    val content: List<HelloAoContentElement> = emptyList()
)

@Serializable
data class HelloAoChapterResponse(
    val translation: HelloAoTranslation? = null,
    val book: HelloAoBook? = null,
    val numberOfVerses: Int = 0,
    val chapter: HelloAoChapter? = null
)

/**
 * Pure Kotlin random Bible verse engine backed by the verified
 * https://bible.helloao.org/api/BSB/{BOOK_ID}/{CHAPTER}.simple.json schema.
 */
object RandomBibleVerseEngine {

    const val API_BASE_URL = "https://bible.helloao.org/api"
    const val DEFAULT_TRANSLATION = "BSB"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /** Exact 66-book catalog verified against /api/BSB/books.json (1,189 total chapters). */
    val allBooks: List<BibleBookRef> = listOf(
        BibleBookRef("GEN", "Genesis", 50),
        BibleBookRef("EXO", "Exodus", 40),
        BibleBookRef("LEV", "Leviticus", 27),
        BibleBookRef("NUM", "Numbers", 36),
        BibleBookRef("DEU", "Deuteronomy", 34),
        BibleBookRef("JOS", "Joshua", 24),
        BibleBookRef("JDG", "Judges", 21),
        BibleBookRef("RUT", "Ruth", 4),
        BibleBookRef("1SA", "1 Samuel", 31),
        BibleBookRef("2SA", "2 Samuel", 24),
        BibleBookRef("1KI", "1 Kings", 22),
        BibleBookRef("2KI", "2 Kings", 25),
        BibleBookRef("1CH", "1 Chronicles", 29),
        BibleBookRef("2CH", "2 Chronicles", 36),
        BibleBookRef("EZR", "Ezra", 10),
        BibleBookRef("NEH", "Nehemiah", 13),
        BibleBookRef("EST", "Esther", 10),
        BibleBookRef("JOB", "Job", 42),
        BibleBookRef("PSA", "Psalms", 150),
        BibleBookRef("PRO", "Proverbs", 31),
        BibleBookRef("ECC", "Ecclesiastes", 12),
        BibleBookRef("SNG", "Song of Solomon", 8),
        BibleBookRef("ISA", "Isaiah", 66),
        BibleBookRef("JER", "Jeremiah", 52),
        BibleBookRef("LAM", "Lamentations", 5),
        BibleBookRef("EZK", "Ezekiel", 48),
        BibleBookRef("DAN", "Daniel", 12),
        BibleBookRef("HOS", "Hosea", 14),
        BibleBookRef("JOL", "Joel", 3),
        BibleBookRef("AMO", "Amos", 9),
        BibleBookRef("OBA", "Obadiah", 1),
        BibleBookRef("JON", "Jonah", 4),
        BibleBookRef("MIC", "Micah", 7),
        BibleBookRef("NAM", "Nahum", 3),
        BibleBookRef("HAB", "Habakkuk", 3),
        BibleBookRef("ZEP", "Zephaniah", 3),
        BibleBookRef("HAG", "Haggai", 2),
        BibleBookRef("ZEC", "Zechariah", 14),
        BibleBookRef("MAL", "Malachi", 4),
        BibleBookRef("MAT", "Matthew", 28),
        BibleBookRef("MRK", "Mark", 16),
        BibleBookRef("LUK", "Luke", 24),
        BibleBookRef("JHN", "John", 21),
        BibleBookRef("ACT", "Acts", 28),
        BibleBookRef("ROM", "Romans", 16),
        BibleBookRef("1CO", "1 Corinthians", 16),
        BibleBookRef("2CO", "2 Corinthians", 13),
        BibleBookRef("GAL", "Galatians", 6),
        BibleBookRef("EPH", "Ephesians", 6),
        BibleBookRef("PHP", "Philippians", 4),
        BibleBookRef("COL", "Colossians", 4),
        BibleBookRef("1TH", "1 Thessalonians", 5),
        BibleBookRef("2TH", "2 Thessalonians", 3),
        BibleBookRef("1TI", "1 Timothy", 6),
        BibleBookRef("2TI", "2 Timothy", 4),
        BibleBookRef("TIT", "Titus", 3),
        BibleBookRef("PHM", "Philemon", 1),
        BibleBookRef("HEB", "Hebrews", 13),
        BibleBookRef("JAS", "James", 5),
        BibleBookRef("1PE", "1 Peter", 5),
        BibleBookRef("2PE", "2 Peter", 3),
        BibleBookRef("1JN", "1 John", 5),
        BibleBookRef("2JN", "2 John", 1),
        BibleBookRef("3JN", "3 John", 1),
        BibleBookRef("JUD", "Jude", 1),
        BibleBookRef("REV", "Revelation", 22)
    )

    val totalChapters: Int = allBooks.sumOf { it.numberOfChapters }

    private val psalmSuperscriptionRegex = Regex(
        "^(?:For the choirmaster[^.]*\\.\\s*|To the choirmaster[^.]*\\.\\s*|A (?:Psalm|Song|Maskil|Maschil|Miktam|Prayer) of [^.!?]+[.!?]\\s*|Of [A-Z][a-z]+\\.\\s*|A song of ascents[^.]*\\.\\s*)+",
        RegexOption.IGNORE_CASE
    )
    private val emDashSpacingRegex = Regex("\\s*—\\s*")
    private val iamTypoRegex = Regex("\\bIam\\b")
    private val openingQuoteSpacingRegex = Regex("([,:;.!?])([\u201C\"])")
    private val closingQuoteSpacingRegex = Regex("\\s+([\u201D”])")
    private val multiSpaceRegex = Regex("\\s+")

    /** Picks a random (book, chapter) uniformly across all 1,189 chapters in the 66-book canon. */
    fun pickRandomChapter(random: Random = Random.Default): Pair<BibleBookRef, Int> {
        var target = random.nextInt(totalChapters)
        for (book in allBooks) {
            if (target < book.numberOfChapters) {
                return book to (target + 1)
            }
            target -= book.numberOfChapters
        }
        return allBooks.first() to 1
    }

    fun buildChapterUrl(
        bookId: String,
        chapter: Int,
        translation: String = DEFAULT_TRANSLATION
    ): String = "$API_BASE_URL/${translation.uppercase()}/${bookId.uppercase()}/$chapter.simple.json"

    /**
     * Parses a verified `bible.helloao.org` `.simple.json` chapter payload into clean
     * [RandomBibleVerse] entries. Ignores headings, line breaks, and empty items.
     */
    fun parseChapterJson(rawJson: String): List<RandomBibleVerse> {
        if (rawJson.isBlank()) return emptyList()
        val parsed = runCatching {
            json.decodeFromString<HelloAoChapterResponse>(rawJson)
        }.getOrNull() ?: return emptyList()

        val translationId = parsed.translation?.shortName?.ifBlank { parsed.translation.id }
            ?.ifBlank { DEFAULT_TRANSLATION } ?: DEFAULT_TRANSLATION
        val bookId = parsed.book?.id?.uppercase().orEmpty()
        val rawBookName = parsed.book?.commonName?.ifBlank { parsed.book.name }.orEmpty()
        val displayBook = if (rawBookName.equals("Psalms", ignoreCase = true)) "Psalm" else rawBookName
        val chapterNum = parsed.chapter?.number ?: 0
        if (chapterNum <= 0 || displayBook.isBlank()) return emptyList()

        return parsed.chapter?.content
            .orEmpty()
            .filter { it.type == "verse" && it.number != null && it.number > 0 && it.text.isNotBlank() }
            .mapNotNull { elem ->
                val num = elem.number ?: return@mapNotNull null
                val cleaned = cleanVerseText(elem.text)
                if (cleaned.isBlank()) return@mapNotNull null
                RandomBibleVerse(
                    bookId = bookId,
                    bookName = displayBook,
                    chapter = chapterNum,
                    verse = num,
                    reference = "$displayBook $chapterNum:$num",
                    text = cleaned,
                    translation = translationId
                )
            }
    }

    fun cleanVerseText(raw: String): String {
        var text = raw.replace("\r\n", " ").replace("\n", " ").replace("\r", " ")
        text = text.replace(psalmSuperscriptionRegex, "")
        text = text.replace(openingQuoteSpacingRegex, "$1 $2")
        text = text.replace(closingQuoteSpacingRegex, "$1")
        text = text.replace(emDashSpacingRegex, "—")
        text = text.replace(iamTypoRegex, "I am")
        text = text.replace(multiSpaceRegex, " ").trim()

        // Strip unmatched outer curly quote edge when verse starts/ends mid-quotation
        if (text.startsWith('\u201C') && !text.contains('\u201D')) {
            text = text.removePrefix("\u201C").trim()
        } else if (text.endsWith('\u201D') && !text.contains('\u201C')) {
            text = text.removeSuffix("\u201D").trim()
        }
        return text
    }

    /**
     * Chooses a compact, readable verse suitable for the Home "A quiet pause" card.
     * Prefers verses between 28 and 210 characters; falls back cleanly to any verse.
     */
    fun pickCompactVerse(
        verses: List<RandomBibleVerse>,
        random: Random = Random.Default
    ): RandomBibleVerse? {
        if (verses.isEmpty()) return null
        val compact = verses.filter { it.text.length in 28..210 }
        val pool = if (compact.isNotEmpty()) compact else verses
        return pool[random.nextInt(pool.size)]
    }

    /**
     * Shuffles a pool deterministically or randomly while ensuring the first element
     * never immediately repeats [lastId] when the pool has 2+ items.
     */
    fun <T> shuffleAvoidingImmediateRepeat(
        items: List<T>,
        idSelector: (T) -> String,
        lastId: String?,
        random: Random = Random.Default
    ): List<T> {
        if (items.size <= 1) return items
        val shuffled = items.shuffled(random).toMutableList()
        if (lastId != null && idSelector(shuffled.first()) == lastId) {
            val swapIndex = shuffled.indexOfFirst { idSelector(it) != lastId }
            if (swapIndex > 0) {
                val temp = shuffled[0]
                shuffled[0] = shuffled[swapIndex]
                shuffled[swapIndex] = temp
            }
        }
        return shuffled
    }
}
