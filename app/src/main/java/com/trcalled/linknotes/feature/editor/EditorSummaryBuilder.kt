package com.trcalled.linknotes.feature.editor

import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.ui.FriendlyDateFormatter

object EditorSummaryBuilder {

    fun buildCleanSummary(
        mode: NoteMode,
        title: String,
        speaker: String,
        series: String,
        churchOrEvent: String,
        passage: String,
        keyVerse: String,
        tags: List<String>,
        sections: Map<String, String>,
        body: String,
        updatedAtEpochMs: Long
    ): String = buildString {
        appendLine("${mode.displayName} — ${title.ifBlank { "Untitled" }}")
        val dateText = FriendlyDateFormatter.formatFullDate(updatedAtEpochMs.takeIf { it > 0L } ?: System.currentTimeMillis())
        if (dateText.isNotBlank()) appendLine("Date: $dateText")
        if (speaker.isNotBlank()) appendLine("Speaker: $speaker")
        if (series.isNotBlank()) appendLine("Series: $series")
        if (churchOrEvent.isNotBlank()) appendLine("Church / Event: $churchOrEvent")
        if (passage.isNotBlank()) appendLine("Passage: $passage")
        if (keyVerse.isNotBlank()) appendLine("Key Verse: $keyVerse")
        if (tags.isNotEmpty()) appendLine("Tags: ${tags.joinToString(", ")}")

        val nonEmptySections = sections.filterValues { it.isNotBlank() }
        if (nonEmptySections.isNotEmpty()) {
            appendLine()
            nonEmptySections.forEach { (label, content) ->
                appendLine("[$label]")
                appendLine(content.trim())
                appendLine()
            }
        }

        if (body.isNotBlank()) {
            appendLine()
            appendLine(body.trim())
        }

        val takeaways = body.lineSequence()
            .map { it.trim() }
            .filter { it.startsWith(">> ") && it.length > 3 }
            .map { it.removePrefix(">> ").trim() }
            .toList()
        if (takeaways.isNotEmpty()) {
            appendLine()
            appendLine("Key Takeaways:")
            takeaways.forEach { appendLine("• $it") }
        }

        appendLine()
        append("— Written in L∫NK (Life Is Nothing without the King)")
    }.trim()
}
