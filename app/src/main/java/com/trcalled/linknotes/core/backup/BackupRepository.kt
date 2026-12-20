package com.trcalled.linknotes.core.backup

import android.content.Context
import android.net.Uri
import com.trcalled.linknotes.BuildConfig
import com.trcalled.linknotes.core.data.LinkNotesRepository
import com.trcalled.linknotes.core.media.LocalImageStorage
import com.trcalled.linknotes.core.ui.FriendlyDateFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Dual SAF Backup & Restore (.zip archive + readable .md export).
 * Enforces strict ZIP-slip validation and decompression byte limits.
 */
object BackupRepository {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportFullZip(
        context: Context,
        destinationUri: Uri,
        repository: LinkNotesRepository
    ): BackupOutcome = withContext(Dispatchers.IO) {
        runCatching {
            val notes = repository.getAllNotesOnce()
            val prayers = repository.getAllPrayersOnce()
            val prefs = repository.preferences.preferences.value.toSnapshot()

            val archive = LinkBackupArchive(
                formatVersion = 1,
                appVersion = BuildConfig.VERSION_NAME,
                exportedAtEpochMs = System.currentTimeMillis(),
                notes = notes,
                prayers = prayers,
                preferences = prefs
            )
            val payloadBytes = json.encodeToString(archive).toByteArray(StandardCharsets.UTF_8)

            val referencedImages = notes
                .flatMap { it.imagePathList() }
                .mapNotNull { LocalImageStorage.sanitizeFileName(it) }
                .toSet()

            var writtenImages = 0
            context.contentResolver.openOutputStream(destinationUri)?.use { rawOut ->
                ZipOutputStream(rawOut).use { zip ->
                    zip.putNextEntry(ZipEntry(ZipSecurityValidator.BACKUP_JSON_ENTRY))
                    zip.write(payloadBytes)
                    zip.closeEntry()

                    referencedImages.forEach { fileName ->
                        val file = LocalImageStorage.resolveImageFile(context, fileName) ?: return@forEach
                        if (!file.exists() || !file.isFile) return@forEach
                        zip.putNextEntry(ZipEntry("${ZipSecurityValidator.IMAGES_PREFIX}$fileName"))
                        file.inputStream().use { input -> input.copyTo(zip) }
                        zip.closeEntry()
                        writtenImages++
                    }
                }
            } ?: return@withContext BackupOutcome.Error("Could not open that destination file.")

            BackupOutcome.ExportSuccess(notes.size, prayers.size, writtenImages)
        }.getOrElse {
            BackupOutcome.Error("Backup failed: ${it.localizedMessage ?: "unknown error"}")
        }
    }

    suspend fun restoreFromZip(
        context: Context,
        sourceUri: Uri,
        repository: LinkNotesRepository,
        mode: RestoreMode
    ): BackupOutcome = withContext(Dispatchers.IO) {
        runCatching {
            val imagesBaseDir = LocalImageStorage.imagesDir(context).canonicalFile
            var archive: LinkBackupArchive? = null
            var entryCount = 0
            var totalBytes = 0L
            val restoredFiles = mutableListOf<File>()
            var restoredImagesCount = 0

            context.contentResolver.openInputStream(sourceUri)?.use { rawIn ->
                ZipInputStream(rawIn).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        entryCount++
                        if (entryCount > ZipSecurityValidator.MAX_ENTRY_COUNT) {
                            return@withContext BackupOutcome.Error("Backup file has too many items to import safely.")
                        }

                        if (!entry.isDirectory) {
                            val name = entry.name
                            when {
                                ZipSecurityValidator.isSafeJsonEntry(name) -> {
                                    val buffer = ByteArrayOutputStream()
                                    val copied = copyBounded(zip, buffer, ZipSecurityValidator.MAX_SINGLE_ENTRY_BYTES)
                                    totalBytes += copied
                                    if (totalBytes > ZipSecurityValidator.MAX_TOTAL_UNCOMPRESSED_BYTES) {
                                        return@withContext BackupOutcome.Error("Backup file exceeds the safe size limit.")
                                    }
                                    val text = buffer.toString(StandardCharsets.UTF_8.name())
                                    archive = json.decodeFromString<LinkBackupArchive>(text)
                                }

                                else -> {
                                    val safeLeaf = ZipSecurityValidator.validateImageEntryName(name)
                                    if (safeLeaf != null) {
                                        val target = File(imagesBaseDir, safeLeaf).canonicalFile
                                        if (!target.path.startsWith(imagesBaseDir.path + File.separator)) {
                                            return@withContext BackupOutcome.Error("Rejected unsafe file path in backup.")
                                        }
                                        val tempTarget = File(imagesBaseDir, "$safeLeaf.tmp")
                                        val copied = FileOutputStream(tempTarget).use { out ->
                                            copyBounded(zip, out, ZipSecurityValidator.MAX_SINGLE_ENTRY_BYTES)
                                        }
                                        totalBytes += copied
                                        if (totalBytes > ZipSecurityValidator.MAX_TOTAL_UNCOMPRESSED_BYTES) {
                                            tempTarget.delete()
                                            return@withContext BackupOutcome.Error("Backup file exceeds the safe size limit.")
                                        }
                                        if (target.exists()) target.delete()
                                        tempTarget.renameTo(target)
                                        restoredFiles += target
                                        restoredImagesCount++
                                    }
                                }
                            }
                        }

                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            } ?: return@withContext BackupOutcome.Error("Could not read that backup file.")

            val decoded = archive
                ?: return@withContext BackupOutcome.Error("This .zip file doesn't look like an L∫NK backup.")

            when (mode) {
                RestoreMode.REPLACE -> {
                    repository.replaceAllData(decoded.notes, decoded.prayers)
                    repository.preferences.applySnapshot(decoded.preferences)
                    val keepNames = decoded.notes.flatMap { it.imagePathList() }.toSet()
                    LocalImageStorage.cleanupUnusedImages(context, keepNames)
                }
                RestoreMode.MERGE -> {
                    repository.mergeData(decoded.notes, decoded.prayers)
                }
            }

            BackupOutcome.RestoreSuccess(
                notesCount = decoded.notes.size,
                prayersCount = decoded.prayers.size,
                imagesCount = restoredImagesCount
            )
        }.getOrElse {
            BackupOutcome.Error("Restore failed: ${it.localizedMessage ?: "invalid backup file"}")
        }
    }

    suspend fun exportReadableMarkdown(
        context: Context,
        destinationUri: Uri,
        repository: LinkNotesRepository
    ): BackupOutcome = withContext(Dispatchers.IO) {
        runCatching {
            val notes = repository.getAllNotesOnce()
            val prayers = repository.getAllPrayersOnce()

            context.contentResolver.openOutputStream(destinationUri)?.use { rawOut ->
                OutputStreamWriter(rawOut, StandardCharsets.UTF_8).use { writer ->
                    writer.appendLine("# L∫NK Notes Export")
                    writer.appendLine("_Life Is Nothing without the King_")
                    writer.appendLine()
                    writer.appendLine("Exported: ${FriendlyDateFormatter.formatFullDate(System.currentTimeMillis())}")
                    writer.appendLine()

                    notes.forEach { note ->
                        writer.appendLine("---")
                        writer.appendLine("## ${note.title.ifBlank { "Untitled ${note.mode.shortLabel}" }}")
                        writer.appendLine("- **Style:** ${note.mode.displayName}")
                        if (note.updatedAtEpochMs > 0L) {
                            writer.appendLine("- **Date:** ${FriendlyDateFormatter.formatFullDate(note.updatedAtEpochMs)}")
                        }
                        if (note.speaker.isNotBlank()) writer.appendLine("- **Speaker:** ${note.speaker}")
                        if (note.series.isNotBlank()) writer.appendLine("- **Series:** ${note.series}")
                        if (note.churchOrEvent.isNotBlank()) writer.appendLine("- **Church / Event:** ${note.churchOrEvent}")
                        if (note.passage.isNotBlank()) writer.appendLine("- **Passage:** ${note.passage}")
                        if (note.keyVerse.isNotBlank()) writer.appendLine("- **Key Verse:** ${note.keyVerse}")
                        if (note.tags.isNotBlank()) writer.appendLine("- **Tags:** ${note.tags}")
                        writer.appendLine()

                        val sections = repository.decodeSections(note.structuredSectionsJson)
                        sections.forEach { (label, content) ->
                            if (content.isNotBlank()) {
                                writer.appendLine("### $label")
                                writer.appendLine(content.trim())
                                writer.appendLine()
                            }
                        }

                        if (note.body.isNotBlank()) {
                            writer.appendLine(note.body.trim())
                            writer.appendLine()
                        }
                    }

                    if (prayers.isNotEmpty()) {
                        writer.appendLine("---")
                        writer.appendLine("# Prayers & Testimonies")
                        writer.appendLine()
                        prayers.forEach { p ->
                            val marker = if (p.status.name == "ANSWERED") "[Answered]" else "[Praying]"
                            writer.appendLine("## $marker ${p.title}")
                            if (p.linkedVerseRef.isNotBlank()) writer.appendLine("- **Verse:** ${p.linkedVerseRef}")
                            if (p.details.isNotBlank()) writer.appendLine("\n${p.details}")
                            if (p.testimonyNote.isNotBlank()) writer.appendLine("\n> Testimony: ${p.testimonyNote}")
                            writer.appendLine()
                        }
                    }
                }
            } ?: return@withContext BackupOutcome.Error("Could not open that destination file.")

            BackupOutcome.MarkdownSuccess(notes.size)
        }.getOrElse {
            BackupOutcome.Error("Export failed: ${it.localizedMessage ?: "unknown error"}")
        }
    }

    private fun copyBounded(
        input: java.io.InputStream,
        output: java.io.OutputStream,
        maxBytes: Long
    ): Long {
        val buf = ByteArray(8192)
        var total = 0L
        while (true) {
            val read = input.read(buf)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                throw SecurityException("Entry exceeded max allowed uncompressed size.")
            }
            output.write(buf, 0, read)
        }
        return total
    }
}
