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

    suspend fun getAllNotesOnce(): List<NoteEntity> = noteDao.getAllNotesOnce()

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

    suspend fun replaceAllData(
        notes: List<NoteEntity>,
        prayers: List<PrayerEntity>
    ) {
        noteDao.deleteAll()
        prayerDao.deleteAll()
        noteDao.upsertAll(notes)
        prayerDao.upsertAll(prayers)
    }

    suspend fun mergeData(
        notes: List<NoteEntity>,
        prayers: List<PrayerEntity>
    ) {
        // Assign id = 0 for notes/prayers so existing items are never accidentally clobbered by matching IDs.
        val existingNotes = noteDao.getAllNotesOnce()
        val existingKeys = existingNotes.map { "${it.createdAtEpochMs}|${it.title}" }.toSet()
        val newNotes = notes.filter { "${it.createdAtEpochMs}|${it.title}" !in existingKeys }
            .map { it.copy(id = 0L) }
        if (newNotes.isNotEmpty()) noteDao.upsertAll(newNotes)

        val existingPrayers = prayerDao.getAllPrayersOnce()
        val existingPrayerKeys = existingPrayers.map { "${it.createdAtEpochMs}|${it.title}" }.toSet()
        val newPrayers = prayers.filter { "${it.createdAtEpochMs}|${it.title}" !in existingPrayerKeys }
            .map { it.copy(id = 0L, noteId = null) }
        if (newPrayers.isNotEmpty()) prayerDao.upsertAll(newPrayers)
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

    suspend fun getAllPrayersOnce(): List<PrayerEntity> = prayerDao.getAllPrayersOnce()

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
