package com.trcalled.linknotes.core.mentor

import com.trcalled.linknotes.core.data.NoteMode

/**
 * Pure offline policy determining whether a Personal Devotion note is unlocked
 * to share with a mentor or accountability partner.
 */
object MentorCheckInPolicy {

    data class GateState(
        val canSend: Boolean,
        val promptMessage: String
    )

    fun evaluate(
        mode: NoteMode,
        validLocalImageCount: Int,
        mentorName: String
    ): GateState {
        if (mode != NoteMode.DEVOTION) {
            return GateState(
                canSend = false,
                promptMessage = "Mentor check-in is available for Personal Devotion notes."
            )
        }
        val partnerLabel = mentorName.trim().ifBlank { "your mentor or partner" }
        return if (validLocalImageCount > 0) {
            GateState(
                canSend = true,
                promptMessage = "Ready to share with $partnerLabel. Text will also copy so you can paste into any chat app."
            )
        } else {
            GateState(
                canSend = false,
                promptMessage = "Attach at least 1 Bible photo or verse screenshot to unlock sending to $partnerLabel."
            )
        }
    }

    fun formatCheckInMessage(
        userName: String,
        churchOrGroup: String,
        mentorName: String,
        title: String,
        passage: String,
        keyVerse: String,
        sections: Map<String, String>,
        body: String,
        dateLabel: String
    ): String = buildString {
        appendLine("L∫NK Devotion Check-In")
        val fromParts = listOf(userName.trim(), churchOrGroup.trim()).filter { it.isNotEmpty() }
        if (fromParts.isNotEmpty()) appendLine("From: ${fromParts.joinToString(" · ")}")
        if (mentorName.isNotBlank()) appendLine("To: ${mentorName.trim()}")
        if (dateLabel.isNotBlank()) appendLine("Date: $dateLabel")
        appendLine()
        if (title.isNotBlank()) appendLine(title.trim())
        if (passage.isNotBlank()) appendLine("Passage: ${passage.trim()}")
        if (keyVerse.isNotBlank()) appendLine("Key Verse: ${keyVerse.trim()}")

        val filledSections = sections.filterValues { it.isNotBlank() }
        if (filledSections.isNotEmpty()) {
            appendLine()
            filledSections.forEach { (label, content) ->
                appendLine("$label: ${content.trim()}")
            }
        }
        if (body.isNotBlank()) {
            appendLine()
            appendLine(body.trim())
        }
        appendLine()
        append("— Sent via L∫NK (Life Is Nothing without the King)")
    }.trim()
}
