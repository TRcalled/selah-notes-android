package com.trcalled.linknotes.core.backup

import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.data.PreferencesSnapshot
import kotlinx.serialization.Serializable

@Serializable
data class LinkBackupArchive(
    val formatVersion: Int = 1,
    val appVersion: String = "1.0.0",
    val exportedAtEpochMs: Long = 0L,
    val notes: List<NoteEntity> = emptyList(),
    val prayers: List<PrayerEntity> = emptyList(),
    val preferences: PreferencesSnapshot = PreferencesSnapshot()
)

enum class RestoreMode { MERGE, REPLACE }

sealed class BackupOutcome {
    data class ExportSuccess(val notesCount: Int, val prayersCount: Int, val imagesCount: Int) : BackupOutcome()
    data class MarkdownSuccess(val notesCount: Int) : BackupOutcome()
    data class RestoreSuccess(val notesCount: Int, val prayersCount: Int, val imagesCount: Int) : BackupOutcome()
    data class Error(val message: String) : BackupOutcome()
}

/**
 * Security validator enforcing strict ZIP entry path rules and decompression caps
 * to defend against ZIP-slip path traversal and zip bombs.
 */
object ZipSecurityValidator {
    const val MAX_ENTRY_COUNT = 2_000
    const val MAX_SINGLE_ENTRY_BYTES = 16L * 1024L * 1024L // 16 MB per file
    const val MAX_TOTAL_UNCOMPRESSED_BYTES = 200L * 1024L * 1024L // 200 MB total archive
    const val BACKUP_JSON_ENTRY = "backup.json"
    const val IMAGES_PREFIX = "images/"

    /**
     * Validates an image entry name inside a backup ZIP and returns the safe leaf filename,
     * or null if the entry attempts traversal, absolute paths, or unexpected characters.
     */
    fun validateImageEntryName(entryName: String): String? {
        val normalized = entryName.replace('\\', '/')
        if (normalized.startsWith("/") || normalized.contains("..") || normalized.contains(':')) {
            return null
        }
        if (!normalized.startsWith(IMAGES_PREFIX)) return null
        val leaf = normalized.removePrefix(IMAGES_PREFIX)
        if (leaf.isEmpty() || leaf.contains('/')) return null
        val safePattern = Regex("^[A-Za-z0-9._-]+$")
        if (!safePattern.matches(leaf)) return null
        val lower = leaf.lowercase()
        val allowedExt = lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
            lower.endsWith(".png") || lower.endsWith(".webp")
        return if (allowedExt) leaf else null
    }

    fun isSafeJsonEntry(entryName: String): Boolean {
        val normalized = entryName.replace('\\', '/')
        return normalized == BACKUP_JSON_ENTRY
    }
}
