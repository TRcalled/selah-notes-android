package com.trcalled.linknotes.core.data

import com.trcalled.linknotes.core.bible.VerseDetector
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LinkNotesRepository(
    private val noteDao: NoteDao,
    private val prayerDao: PrayerDao,
    val preferences: PreferencesRepository
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun observeAllNotes(): Flow<List<NoteEntity>> = noteDao.observeAllNotes()

    fun observePinnedNotes(): Flow<List<NoteEntity>> = noteDao.observePinnedNotes()

    fun observeNoteById(noteId: Long): Flow<NoteEntity?> = noteDao.observeNoteById(noteId)

    suspend fun getNoteById(noteId: Long): NoteEntity? = noteDao.getNoteById(noteId)

    suspend fun saveNote(note: NoteEntity): Long {
        val now = System.currentTimeMillis()
        val created = if (note.createdAtEpochMs == 0L) now else note.createdAtEpochMs
        val extractedBooks = VerseDetector.extractCanonicalBooks(
            note.passage,
            note.keyVerse,
            note.title,
            note.body,
            note.structuredSectionsJson
        ).joinToString(",")

        val enriched = note.copy(
            bibleBooks = extractedBooks,
            createdAtEpochMs = created,
            updatedAtEpochMs = now
        )
        val id = noteDao.upsert(enriched)

        if (note.mode == NoteMode.DEVOTION && (note.title.isNotBlank() || note.body.isNotBlank() || note.passage.isNotBlank())) {
            preferences.recordDevotionCompletion()
        }
        return id
    }

    suspend fun setPinnedToReflect(noteId: Long, pinned: Boolean) {
        noteDao.setPinnedToReflect(noteId, pinned, System.currentTimeMillis())
    }

    suspend fun deleteNote(noteId: Long) {
        noteDao.deleteById(noteId)
    }

    fun encodeSections(sections: Map<String, String>): String {
        val nonBlank = sections.filterValues { it.isNotBlank() }
        if (nonBlank.isEmpty()) return ""
        return runCatching { json.encodeToString(nonBlank) }.getOrDefault("")
    }

    fun decodeSections(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        return runCatching { json.decodeFromString<Map<String, String>>(raw) }.getOrDefault(emptyMap())
    }

    // Prayers & Testimonies
    fun observeAllPrayers(): Flow<List<PrayerEntity>> = prayerDao.observeAllPrayers()

    fun observeTestimonies(): Flow<List<PrayerEntity>> = prayerDao.observeTestimonies()

    suspend fun savePrayer(prayer: PrayerEntity): Long {
        val now = System.currentTimeMillis()
        val normalized = prayer.copy(
            createdAtEpochMs = if (prayer.createdAtEpochMs == 0L) now else prayer.createdAtEpochMs,
            answeredAtEpochMs = if (prayer.status == PrayerStatus.ANSWERED) {
                prayer.answeredAtEpochMs ?: now
            } else {
                null
            },
            isTestimony = prayer.isTestimony || (prayer.status == PrayerStatus.ANSWERED && prayer.testimonyNote.isNotBlank())
        )
        return prayerDao.upsert(normalized)
    }

    suspend fun markPrayerAnswered(
        prayerId: Long,
        testimonyNote: String = "",
        saveAsTestimony: Boolean = testimonyNote.isNotBlank()
    ) {
        val now = System.currentTimeMillis()
        prayerDao.updateAnswerState(
            prayerId = prayerId,
            status = PrayerStatus.ANSWERED,
            answeredAt = now,
            testimonyNote = testimonyNote.trim(),
            isTestimony = saveAsTestimony
        )
    }

    suspend fun reopenPrayer(prayerId: Long) {
        prayerDao.updateAnswerState(
            prayerId = prayerId,
            status = PrayerStatus.PRAYING,
            answeredAt = null,
            testimonyNote = "",
            isTestimony = false
        )
    }

    suspend fun deletePrayer(prayerId: Long) {
        prayerDao.deleteById(prayerId)
    }
}
