package com.trcalled.linknotes.feature.home

import androidx.compose.runtime.Immutable
import com.trcalled.linknotes.core.bible.BsbOfflineVerseBank
import com.trcalled.linknotes.core.bible.RandomBibleVerse
import com.trcalled.linknotes.core.bible.RandomBibleVerseEngine
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.data.PrayerStatus
import kotlin.random.Random

@Immutable
data class ReflectCardItem(
    val id: String,
    val badge: String,
    val quote: String,
    val reference: String,
    val sourceLabel: String = "BSB",
    val linkedNoteId: Long? = null,
    val openPrayersTab: Boolean = false
)

object ReflectDeckBuilder {

    fun buildDeck(
        notes: List<NoteEntity>,
        prayers: List<PrayerEntity>,
        cachedLiveVerses: List<RandomBibleVerse> = emptyList(),
        offlineVerses: List<RandomBibleVerse> = BsbOfflineVerseBank.verses,
        lastShownId: String? = null,
        random: Random = Random.Default
    ): List<ReflectCardItem> {
        val personalItems = mutableListOf<ReflectCardItem>()

        // 1. Pinned notes / saved reflections
        notes.filter { it.isPinnedToReflect }.forEach { note ->
            val takeaway = extractTakeaway(note.body)
            val displayQuote = when {
                takeaway.isNotBlank() -> takeaway
                note.title.isNotBlank() -> note.title
                note.body.isNotBlank() -> note.body.lineSequence().firstOrNull { it.isNotBlank() }?.take(160).orEmpty()
                else -> "Saved moment from your ${note.mode.shortLabel.lowercase()}."
            }
            val ref = note.keyVerse.ifBlank {
                note.passage.ifBlank {
                    VerseDetector.detectFirst(note.body)?.normalizedText ?: note.mode.shortLabel
                }
            }
            personalItems += ReflectCardItem(
                id = "note_${note.id}",
                badge = "A quiet pause",
                quote = displayQuote,
                reference = ref,
                sourceLabel = "Saved note",
                linkedNoteId = note.id
            )
        }

        // 2. Answered prayer testimonies
        prayers.filter { it.status == PrayerStatus.ANSWERED && (it.isTestimony || it.testimonyNote.isNotBlank()) }
            .forEach { prayer ->
                val text = prayer.testimonyNote.ifBlank { prayer.title }
                personalItems += ReflectCardItem(
                    id = "prayer_${prayer.id}",
                    badge = "A quiet pause",
                    quote = text,
                    reference = prayer.linkedVerseRef.ifBlank { prayer.title },
                    sourceLabel = "Testimony",
                    openPrayersTab = true
                )
            }

        // 3. Past note takeaways (>>) even if not explicitly pinned
        notes.filterNot { it.isPinnedToReflect }
            .take(10)
            .forEach { note ->
                val takeaway = extractTakeaway(note.body)
                if (takeaway.isNotBlank()) {
                    personalItems += ReflectCardItem(
                        id = "takeaway_${note.id}",
                        badge = "A quiet pause",
                        quote = takeaway,
                        reference = note.keyVerse.ifBlank { note.title.ifBlank { note.mode.shortLabel } },
                        sourceLabel = "Saved note",
                        linkedNoteId = note.id
                    )
                }
            }

        // 4. Genuine public-domain BSB Scripture pool (live cached + 100+ verified offline bank)
        val scriptureItems = (cachedLiveVerses + offlineVerses)
            .distinctBy { "${it.bookId}_${it.chapter}_${it.verse}" }
            .map { verse -> verse.toReflectItem() }

        val shuffledScripture = RandomBibleVerseEngine.shuffleAvoidingImmediateRepeat(
            items = scriptureItems,
            idSelector = { it.id },
            lastId = lastShownId,
            random = random
        )
        val shuffledPersonal = personalItems.shuffled(random)

        if (shuffledPersonal.isEmpty()) return shuffledScripture
        if (shuffledScripture.isEmpty()) return shuffledPersonal

        // Cleanly interleave real Scripture with user's pinned notes & answered testimonies
        // (~1 personal memory every 2–3 cards so every session discovers fresh Scripture too).
        val mixed = mutableListOf<ReflectCardItem>()
        var sIdx = 0
        var pIdx = 0
        while (sIdx < shuffledScripture.size || pIdx < shuffledPersonal.size) {
            if (sIdx < shuffledScripture.size) {
                mixed += shuffledScripture[sIdx++]
            }
            if (pIdx < shuffledPersonal.size && (mixed.size % 3 == 1 || sIdx >= shuffledScripture.size)) {
                mixed += shuffledPersonal[pIdx++]
            }
        }

        // Guarantee first item never repeats lastShownId when multiple cards exist
        return if (lastShownId != null && mixed.size > 1 && mixed.first().id == lastShownId) {
            RandomBibleVerseEngine.shuffleAvoidingImmediateRepeat(
                items = mixed,
                idSelector = { it.id },
                lastId = lastShownId,
                random = random
            )
        } else {
            mixed
        }
    }

    fun RandomBibleVerse.toReflectItem(): ReflectCardItem = ReflectCardItem(
        id = "bsb_${bookId}_${chapter}_$verse",
        badge = "A quiet pause",
        quote = text,
        reference = reference,
        sourceLabel = translation.ifBlank { "BSB" }
    )

    private fun extractTakeaway(body: String): String {
        return body.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.startsWith(">> ") && it.length > 4 }
            ?.removePrefix(">> ")
            ?.trim()
            .orEmpty()
    }
}
