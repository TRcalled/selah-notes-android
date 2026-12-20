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
    val keyVerse: String = "",
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L
)
