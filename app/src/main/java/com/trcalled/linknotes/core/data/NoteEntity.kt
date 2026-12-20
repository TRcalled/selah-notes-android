package com.trcalled.linknotes.core.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val mode: NoteMode = NoteMode.SERMON,
    val title: String = "",
    val body: String = "",
    val speaker: String = "",
    val series: String = "",
    val churchOrEvent: String = "",
    val passage: String = "",
    val keyVerse: String = "",
    /** Comma-separated canonical English book names for fast offline filtering. */
    val bibleBooks: String = "",
    /** Comma-separated user tags. */
    val tags: String = "",
    /** JSON-encoded map of section label -> user content (SOAP, Outline, etc.). */
    val structuredSectionsJson: String = "",
    val isPinnedToReflect: Boolean = false,
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L
) {
    fun tagList(): List<String> = tags
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    fun bibleBookList(): List<String> = bibleBooks
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}
