package com.trcalled.linknotes.core.bible

import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.data.PrayerStatus
import com.trcalled.linknotes.feature.home.ReflectDeckBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RandomBibleVerseEngineTest {

    private val sampleHelloAoJson = """
        {
          "translation": {
            "id": "BSB",
            "name": "Berean Standard Bible",
            "shortName": "BSB"
          },
          "book": {
            "id": "JHN",
            "name": "John",
            "commonName": "John",
            "numberOfChapters": 21
          },
          "numberOfVerses": 2,
          "chapter": {
            "number": 3,
            "content": [
              { "type": "heading", "text": "Jesus and Nicodemus" },
              { "type": "line_break", "paragraph": "p" },
              {
                "type": "verse",
                "number": 3,
                "text": "Jesus replied,“Truly, truly, I tell you, no one can see the kingdom of God unless he is born again. ”"
              },
              {
                "type": "verse",
                "number": 16,
                "text": "For God so loved the world that He gave His one and only Son, that everyone who believes in Him shall not perish but have eternal life."
              }
            ]
          }
        }
    """.trimIndent()

    @Test
    fun parseChapterJson_extractsVersesAndNormalizesSpacing() {
        val parsed = RandomBibleVerseEngine.parseChapterJson(sampleHelloAoJson)
        assertEquals(2, parsed.size)

        val v3 = parsed[0]
        assertEquals("JHN", v3.bookId)
        assertEquals("John", v3.bookName)
        assertEquals(3, v3.chapter)
        assertEquals(3, v3.verse)
        assertEquals("John 3:3", v3.reference)
        assertEquals("BSB", v3.translation)
        assertTrue(v3.text.contains("replied, “Truly"))
        assertTrue(v3.text.contains("again.”"))

        val v16 = parsed[1]
        assertEquals("John 3:16", v16.reference)
        assertTrue(v16.text.startsWith("For God so loved"))
    }

    @Test
    fun parseChapterJson_handlesInvalidPayloadGracefully() {
        assertTrue(RandomBibleVerseEngine.parseChapterJson("").isEmpty())
        assertTrue(RandomBibleVerseEngine.parseChapterJson("{not-json}").isEmpty())
    }

    @Test
    fun cleanVerseText_stripsPsalmSuperscriptionAndFixesIamTypo() {
        assertEquals(
            "The LORD is my shepherd; I shall not want.",
            RandomBibleVerseEngine.cleanVerseText("A Psalm of David.\nThe LORD is my shepherd;\nI shall not want.")
        )
        assertEquals(
            "The LORD is my light and my salvation—whom shall I fear?",
            RandomBibleVerseEngine.cleanVerseText("Of David. The LORD is my light and my salvation— whom shall I fear?")
        )
        assertEquals(
            "I am the Alpha and the Omega.",
            RandomBibleVerseEngine.cleanVerseText("Iam the Alpha and the Omega.")
        )
    }

    @Test
    fun catalog_coversAll66BooksAnd1189Chapters() {
        assertEquals(66, RandomBibleVerseEngine.allBooks.size)
        assertEquals(1189, RandomBibleVerseEngine.totalChapters)

        val rng = Random(42)
        repeat(50) {
            val (book, chapter) = RandomBibleVerseEngine.pickRandomChapter(rng)
            assertTrue(chapter in 1..book.numberOfChapters)
            val url = RandomBibleVerseEngine.buildChapterUrl(book.id, chapter)
            assertEquals("https://bible.helloao.org/api/BSB/${book.id}/$chapter.simple.json", url)
        }
    }

    @Test
    fun offlineBank_containsOver100DiverseVerifiedBsbVerses() {
        val bank = BsbOfflineVerseBank.verses
        assertTrue("Expected 100+ verses, got ${bank.size}", bank.size >= 100)
        val distinctBooks = bank.map { it.bookId }.toSet()
        assertTrue("Expected 30+ distinct books, got ${distinctBooks.size}", distinctBooks.size >= 30)
        assertTrue(bank.all { it.translation == "BSB" })
        assertTrue(bank.all { it.reference.isNotBlank() && it.text.isNotBlank() })
        assertTrue(bank.none { it.text.contains("\n") })
        assertEquals(bank.size, bank.distinctBy { it.reference }.size)
    }

    @Test
    fun shuffleAvoidingImmediateRepeat_neverStartsWithLastShownId() {
        val pool = (1..20).map { "bsb_PSA_23_$it" }
        repeat(30) { seed ->
            val lastId = pool[seed % pool.size]
            val shuffled = RandomBibleVerseEngine.shuffleAvoidingImmediateRepeat(
                items = pool,
                idSelector = { it },
                lastId = lastId,
                random = Random(seed)
            )
            assertEquals(pool.size, shuffled.size)
            assertNotEquals(lastId, shuffled.first())
        }
    }

    @Test
    fun pickCompactVerse_prefersDevotionalLengthVerses() {
        val longVerse = RandomBibleVerse("GEN", "Genesis", 1, 1, "Genesis 1:1", "word ".repeat(80), "BSB")
        val shortVerse = RandomBibleVerse("JHN", "John", 11, 35, "John 11:35", "Jesus wept and loved deeply in grace.", "BSB")
        repeat(20) { seed ->
            val picked = RandomBibleVerseEngine.pickCompactVerse(listOf(longVerse, shortVerse), Random(seed))
            assertNotNull(picked)
            assertEquals("John 11:35", picked?.reference)
        }
    }

    @Test
    fun reflectDeckBuilder_mixesPersonalNotesTestimoniesAndBsbVerses() {
        val pinnedNote = NoteEntity(
            id = 10L,
            mode = NoteMode.DEVOTION,
            title = "Morning Trust",
            body = ">> Rest in His faithfulness today.",
            keyVerse = "Psalm 46:10",
            isPinnedToReflect = true
        )
        val testimony = PrayerEntity(
            id = 20L,
            title = "Healing for Mom",
            status = PrayerStatus.ANSWERED,
            testimonyNote = "Doctor gave a completely clear report!",
            isTestimony = true
        )

        val deck = ReflectDeckBuilder.buildDeck(
            notes = listOf(pinnedNote),
            prayers = listOf(testimony),
            lastShownId = "note_10",
            random = Random(7)
        )

        assertTrue(deck.size > 100)
        assertNotEquals("note_10", deck.first().id)
        assertTrue(deck.any { it.sourceLabel == "BSB" })
        assertTrue(deck.any { it.sourceLabel == "Saved note" && it.linkedNoteId == 10L })
        assertTrue(deck.any { it.sourceLabel == "Testimony" && it.openPrayersTab })
    }
}
