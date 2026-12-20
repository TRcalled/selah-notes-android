package com.trcalled.linknotes.core.formatter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAutoFormatterTest {

    @Test
    fun normalizesEnglishAndTagalogShorthandReferences() {
        val raw = "Read jn 3 16 and awit 23 1 before sharing 1 cor 13 4-7."
        val result = LocalAutoFormatter.format(raw)

        assertEquals(
            "Read John 3:16 and Awit 23:1 before sharing 1 Corinthians 13:4–7.",
            result.formattedText
        )
        assertEquals(3, result.refsFormatted)
        assertTrue(result.changed)
    }

    @Test
    fun formatsTakeawaysBulletsNumbersAndRomanNumerals() {
        val raw = buildString {
            appendLine(">>Grace changes how we forgive.")
            appendLine("- First thought")
            appendLine("* Second thought")
            appendLine("1)   Main point")
            appendLine("ii. Sub heading")
            appendLine()
            appendLine()
            appendLine()
            append("Closing prayer")
        }

        val result = LocalAutoFormatter.format(raw)
        val expected = buildString {
            appendLine(">> Grace changes how we forgive.")
            appendLine("• First thought")
            appendLine("• Second thought")
            appendLine("1. Main point")
            appendLine("II. Sub heading")
            appendLine()
            append("Closing prayer")
        }

        assertEquals(expected, result.formattedText)
        assertEquals(1, result.calloutsFormatted)
        assertTrue(result.linesTidied > 0)
    }

    @Test
    fun secondFormatPassIsIdempotent() {
        val first = LocalAutoFormatter.format("jn 3 16\n>>Peace comes from Christ\n- Pray daily")
        val second = LocalAutoFormatter.format(first.formattedText)

        assertEquals(first.formattedText, second.formattedText)
        assertFalse(second.changed)
        assertEquals("Already looking neat and tidy", second.summaryMessage())
    }

    @Test
    fun smartNewlineContinuesBulletsAndNumbersAndExitsOnEmptyItem() {
        // Bullet continuation
        val bulletResult = LocalAutoFormatter.applySmartNewline(
            oldText = "• Trust God",
            newText = "• Trust God\n",
            newCursor = "• Trust God\n".length
        )
        assertNotNull(bulletResult)
        assertEquals("• Trust God\n• ", bulletResult!!.first)
        assertEquals("• Trust God\n• ".length, bulletResult.second)

        // Numbered continuation
        val numberResult = LocalAutoFormatter.applySmartNewline(
            oldText = "1. Seek first",
            newText = "1. Seek first\n",
            newCursor = "1. Seek first\n".length
        )
        assertNotNull(numberResult)
        assertEquals("1. Seek first\n2. ", numberResult!!.first)

        // Exit empty bullet
        val exitBullet = LocalAutoFormatter.applySmartNewline(
            oldText = "• ",
            newText = "• \n",
            newCursor = "• \n".length
        )
        assertNotNull(exitBullet)
        assertEquals("", exitBullet!!.first)
        assertEquals(0, exitBullet.second)

        // Plain text returns null
        assertNull(
            LocalAutoFormatter.applySmartNewline(
                oldText = "Plain line",
                newText = "Plain line\n",
                newCursor = "Plain line\n".length
            )
        )
    }
}
