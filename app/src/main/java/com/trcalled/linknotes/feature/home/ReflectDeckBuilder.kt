package com.trcalled.linknotes.feature.home

import androidx.compose.runtime.Immutable
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.data.PrayerStatus

@Immutable
data class ReflectCardItem(
    val id: String,
    val badge: String,
    val quote: String,
    val reference: String,
    val linkedNoteId: Long? = null,
    val openPrayersTab: Boolean = false
)

object ReflectDeckBuilder {

    private val curatedFallbackDeck: List<ReflectCardItem> = listOf(
        ReflectCardItem(
            id = "fallback_1",
            badge = "A quiet pause",
            quote = "Be still, and know that I am God.",
            reference = "Psalm 46:10"
        ),
        ReflectCardItem(
            id = "fallback_2",
            badge = "Morning mercy",
            quote = "The steadfast love of the Lord never ceases; His mercies never come to an end.",
            reference = "Lamentations 3:22–23"
        ),
        ReflectCardItem(
            id = "fallback_3",
            badge = "Tagalog reflection",
            quote = "Ang Panginoon ang aking pastol; hindi ako magkukulang.",
            reference = "Awit 23:1"
        ),
        ReflectCardItem(
            id = "fallback_4",
            badge = "Living peace",
            quote = "Peace I leave with you; My peace I give to you.",
            reference = "John 14:27"
        ),
        ReflectCardItem(
            id = "fallback_5",
            badge = "Gentle trust",
            quote = "Come to Me, all who labor and are heavy laden, and I will give you rest.",
            reference = "Matthew 11:28"
        )
    )

    fun buildDeck(
        notes: List<NoteEntity>,
        prayers: List<PrayerEntity>
    ): List<ReflectCardItem> {
        val items = mutableListOf<ReflectCardItem>()

        // 1. Pinned notes / key verses
        notes.filter { it.isPinnedToReflect }.forEach { note ->
            val takeaway = extractTakeaway(note.body)
            val displayQuote = when {
                takeaway.isNotBlank() -> takeaway
                note.title.isNotBlank() -> note.title
                note.body.isNotBlank() -> note.body.lineSequence().firstOrNull { it.isNotBlank() }?.take(140).orEmpty()
                else -> "Saved moment from your ${note.mode.shortLabel.lowercase()}."
            }
            val ref = note.keyVerse.ifBlank {
                note.passage.ifBlank {
                    VerseDetector.detectFirst(note.body)?.normalizedText ?: note.mode.shortLabel
                }
            }
            items += ReflectCardItem(
                id = "note_${note.id}",
                badge = "Pinned · ${note.mode.shortLabel}",
                quote = displayQuote,
                reference = ref,
                linkedNoteId = note.id
            )
        }

        // 2. Answered prayer testimonies
        prayers.filter { it.status == PrayerStatus.ANSWERED && (it.isTestimony || it.testimonyNote.isNotBlank()) }
            .forEach { prayer ->
                val text = prayer.testimonyNote.ifBlank { prayer.title }
                items += ReflectCardItem(
                    id = "prayer_${prayer.id}",
                    badge = "Answered testimony",
                    quote = text,
                    reference = prayer.linkedVerseRef.ifBlank { prayer.title },
                    openPrayersTab = true
                )
            }

        // 3. Past note takeaways (>>) even if not explicitly pinned
        notes.filterNot { it.isPinnedToReflect }
            .take(8)
            .forEach { note ->
                val takeaway = extractTakeaway(note.body)
                if (takeaway.isNotBlank()) {
                    items += ReflectCardItem(
                        id = "takeaway_${note.id}",
                        badge = "Past takeaway",
                        quote = takeaway,
                        reference = note.keyVerse.ifBlank { note.title.ifBlank { note.mode.shortLabel } },
                        linkedNoteId = note.id
                    )
                }
            }

        return if (items.isNotEmpty()) items else curatedFallbackDeck
    }

    private fun extractTakeaway(body: String): String {
        return body.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.startsWith(">> ") && it.length > 4 }
            ?.removePrefix(">> ")
            ?.trim()
            .orEmpty()
    }
}
