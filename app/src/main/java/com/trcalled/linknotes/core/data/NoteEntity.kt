package com.trcalled.linknotes.core.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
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
    /** Comma-separated relative filenames stored under filesDir/images/. */
    val imagePaths: String = "",
    /** JSON-encoded map of section label -> user content (SOAP, Outline, etc.). */
    val structuredSectionsJson: String = "",
    /** JSON-encoded structured RichDocument for lossless WYSIWYG blocks & inline spans. */
    val richContentJson: String = "",
    val isPinnedToReflect: Boolean = false,
    /** Timestamp when this Personal Devotion was shared with a mentor / accountability partner. */
    val sentToPartnerAt: Long? = null,
    val sentPartnerName: String = "",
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

    fun imagePathList(): List<String> = imagePaths
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}
