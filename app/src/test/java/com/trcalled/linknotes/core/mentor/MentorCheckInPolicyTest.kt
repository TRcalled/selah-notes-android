package com.trcalled.linknotes.core.mentor

import com.trcalled.linknotes.core.data.NoteMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MentorCheckInPolicyTest {

    @Test
    fun devotionWithoutValidImageStaysLocked() {
        val state = MentorCheckInPolicy.evaluate(
            mode = NoteMode.DEVOTION,
            validLocalImageCount = 0,
            mentorName = "Pastor Mark"
        )
        assertFalse(state.canSend)
        assertTrue(state.promptMessage.contains("Bible photo", ignoreCase = true))
        assertTrue(state.promptMessage.contains("Pastor Mark"))
    }

    @Test
    fun devotionWithValidImageUnlocksSend() {
        val state = MentorCheckInPolicy.evaluate(
            mode = NoteMode.DEVOTION,
            validLocalImageCount = 1,
            mentorName = "Ate Joy"
        )
        assertTrue(state.canSend)
        assertTrue(state.promptMessage.contains("Ate Joy"))
    }

    @Test
    fun nonDevotionModesDoNotUnlockMentorCheckIn() {
        val sermonState = MentorCheckInPolicy.evaluate(
            mode = NoteMode.SERMON,
            validLocalImageCount = 3,
            mentorName = "Pastor Mark"
        )
        assertFalse(sermonState.canSend)
    }

    @Test
    fun formatCheckInMessageIncludesProfileAndDevotionDetails() {
        val message = MentorCheckInPolicy.formatCheckInMessage(
            userName = "Dan",
            churchOrGroup = "Grace Fellowship",
            mentorName = "Pastor Mark",
            title = "Quiet Strength",
            passage = "Awit 23:1",
            keyVerse = "Psalm 46:10",
            sections = mapOf("Application" to "Pause and pray before replying."),
            body = ">> Be still before the Lord.",
            dateLabel = "Dec 21, 2026"
        )
        assertTrue(message.contains("From: Dan · Grace Fellowship"))
        assertTrue(message.contains("To: Pastor Mark"))
        assertTrue(message.contains("Awit 23:1"))
        assertTrue(message.contains("Psalm 46:10"))
        assertTrue(message.contains("Application: Pause and pray before replying."))
        assertTrue(message.contains("L∫NK"))
    }
}
