package com.trcalled.linknotes.core.backup

import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.data.PrayerStatus
import com.trcalled.linknotes.core.data.PreferencesSnapshot
import com.trcalled.linknotes.core.media.LocalImageStorage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZipSecurityAndSerializationTest {

    @Test
    fun rejectsZipSlipAndUnsafePaths() {
        assertNull(ZipSecurityValidator.validateImageEntryName("../evil.jpg"))
        assertNull(ZipSecurityValidator.validateImageEntryName("images/../../evil.jpg"))
        assertNull(ZipSecurityValidator.validateImageEntryName("images/sub/nested.jpg"))
        assertNull(ZipSecurityValidator.validateImageEntryName("/etc/passwd.jpg"))
        assertNull(ZipSecurityValidator.validateImageEntryName("images\\..\\evil.jpg"))
        assertNull(ZipSecurityValidator.validateImageEntryName("images/script.sh"))
        assertNull(ZipSecurityValidator.validateImageEntryName("other/photo.jpg"))

        assertFalse(ZipSecurityValidator.isSafeJsonEntry("../backup.json"))
        assertFalse(ZipSecurityValidator.isSafeJsonEntry("sub/backup.json"))
        assertTrue(ZipSecurityValidator.isSafeJsonEntry("backup.json"))
    }

    @Test
    fun acceptsValidImageEntriesAndSanitizesFilenames() {
        assertEquals("img_12345_abcd.jpg", ZipSecurityValidator.validateImageEntryName("images/img_12345_abcd.jpg"))
        assertEquals("proof.PNG", ZipSecurityValidator.validateImageEntryName("images/proof.PNG"))
        assertNotNull(LocalImageStorage.sanitizeFileName("img_123_abc.jpg"))
        assertNull(LocalImageStorage.sanitizeFileName("../secret.db"))
        assertNull(LocalImageStorage.sanitizeFileName("dir/file.jpg"))
    }

    @Test
    fun backupArchiveRoundTripsCleanlyWithNotesPrayersAndPreferences() {
        val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
        val original = LinkBackupArchive(
            formatVersion = 1,
            appVersion = "1.0.0",
            exportedAtEpochMs = 1_766_246_400_000L,
            notes = listOf(
                NoteEntity(
                    id = 42L,
                    mode = NoteMode.DEVOTION,
                    title = "Morning Peace",
                    body = ">> God is faithful",
                    passage = "Awit 23:1",
                    keyVerse = "Awit 23:1",
                    imagePaths = "img_1.jpg",
                    isPinnedToReflect = true,
                    sentToPartnerAt = 1_766_246_500_000L,
                    sentPartnerName = "Pastor Mark",
                    createdAtEpochMs = 1_766_246_000_000L,
                    updatedAtEpochMs = 1_766_246_500_000L
                )
            ),
            prayers = listOf(
                PrayerEntity(
                    id = 7L,
                    noteId = 42L,
                    title = "Healing for Lola",
                    status = PrayerStatus.ANSWERED,
                    testimonyNote = "She is recovering peacefully.",
                    isTestimony = true
                )
            ),
            preferences = PreferencesSnapshot(
                userName = "Dan",
                churchOrGroup = "Grace Fellowship",
                mentorName = "Pastor Mark",
                devotionStreakCount = 5
            )
        )

        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<LinkBackupArchive>(encoded)

        assertEquals(original, decoded)
    }
}
