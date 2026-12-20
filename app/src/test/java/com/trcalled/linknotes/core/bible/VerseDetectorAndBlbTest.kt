package com.trcalled.linknotes.core.bible

import com.trcalled.linknotes.core.theme.BlbTranslation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VerseDetectorAndBlbTest {

    @Test
    fun detectsEnglishStandardAndShorthandReferences() {
        val sample = "Key verses: jn 3 16, 1 cor 13 4-7, ps 23 1, and Rom 8:28."
        val detected = VerseDetector.detectAll(sample)

        assertEquals(4, detected.size)
        assertEquals("John 3:16", detected[0].normalizedText)
        assertFalse(detected[0].isTagalog)
        assertEquals("1 Corinthians 13:4–7", detected[1].normalizedText)
        assertEquals("Psalm 23:1", detected[2].normalizedText)
        assertEquals("Romans 8:28", detected[3].normalizedText)
    }

    @Test
    fun detectsTagalogBooksAndPreservesTagalogDisplayName() {
        val sample = "Basahin: awit 23 1, Juan 3:16, Mateo 5 3-12, roma 8 28, kawikaan 3 5-6, gawa 1 8, 1 corinto 13 4-7, at Pahayag 21:4."
        val detected = VerseDetector.detectAll(sample)

        assertEquals(
            listOf(
                "Awit 23:1",
                "Juan 3:16",
                "Mateo 5:3–12",
                "Roma 8:28",
                "Kawikaan 3:5–6",
                "Gawa 1:8",
                "1 Corinto 13:4–7",
                "Pahayag 21:4"
            ),
            detected.map { it.normalizedText }
        )
        assertTrue(detected.all { it.isTagalog })
    }

    @Test
    fun ignoresAmbiguousShortWordsWithoutColon() {
        val sample = "This is 10 minutes left and we are in 2 rooms with so 3 chairs."
        val detected = VerseDetector.detectAll(sample)
        assertTrue("Expected no false positives, got: ${detected.map { it.normalizedText }}", detected.isEmpty())
    }

    @Test
    fun extractsCanonicalEnglishBooksForFiltering() {
        val books = VerseDetector.extractCanonicalBooks(
            "awit 23 1",
            "juan 3 16 and John 14:27",
            "pahayag 21 4"
        )
        assertEquals(listOf("Psalms", "John", "Revelation"), books)
    }

    @Test
    fun mapsEnglishAndTagalogReferencesToAccurateBlbUrls() {
        val johnUrl = BlbUrlMapper.buildUrl("jn 3 16", BlbTranslation.ESV)
        assertEquals("https://www.blueletterbible.org/esv/jhn/3/16/", johnUrl)

        val awitUrl = BlbUrlMapper.buildUrl("awit 23 1", BlbTranslation.NKJV)
        assertEquals("https://www.blueletterbible.org/nkjv/psa/23/1/", awitUrl)

        val corintoUrl = BlbUrlMapper.buildUrl("1 corinto 13 4-7", BlbTranslation.NLT)
        assertEquals("https://www.blueletterbible.org/nlt/1co/13/4/", corintoUrl)

        val pahayagUrl = BlbUrlMapper.buildUrl("Pahayag 21:4", BlbTranslation.KJV)
        assertEquals("https://www.blueletterbible.org/kjv/rev/21/4/", pahayagUrl)

        val chapterOnly = VerseDetector.detectFirst("Psalm 46")
        assertNotNull(chapterOnly)
        assertEquals(
            "https://www.blueletterbible.org/esv/psa/46/1/",
            BlbUrlMapper.buildUrl(chapterOnly!!, BlbTranslation.ESV)
        )
    }

    @Test
    fun allSixtySixBooksHaveThreeCharBlbCodes() {
        assertEquals(66, BibleBookCatalog.books.size)
        assertTrue(BibleBookCatalog.books.all { it.blbCode.length == 3 })
    }
}
