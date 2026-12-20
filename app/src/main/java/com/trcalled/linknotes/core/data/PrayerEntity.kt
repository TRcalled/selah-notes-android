package com.trcalled.linknotes.core.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class PrayerStatus(val label: String) {
    PRAYING("Praying"),
    ANSWERED("Answered")
}

@Serializable
@Entity(tableName = "prayers")
data class PrayerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val noteId: Long? = null,
    val title: String = "",
    val details: String = "",
    val linkedVerseRef: String = "",
    val status: PrayerStatus = PrayerStatus.PRAYING,
    val createdAtEpochMs: Long = 0L,
    val answeredAtEpochMs: Long? = null,
    val testimonyNote: String = "",
    val isTestimony: Boolean = false
)
