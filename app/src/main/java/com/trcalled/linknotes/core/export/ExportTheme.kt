package com.trcalled.linknotes.core.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.richtext.HighlightTone
import com.trcalled.linknotes.core.richtext.RichDocument
import java.io.File
import java.util.Locale
import kotlin.math.max

/**
 * Three calm editorial document themes shared across PDF, DOCX, and Quote Poster exports.
 */
enum class DocumentExportTheme(
    val displayName: String,
    val subtitle: String,
    val pageHex: String,
    val inkPrimaryHex: String,
    val inkSecondaryHex: String,
    val inkMutedHex: String,
    val accentHex: String,
    val calloutBgHex: String,
    val hairlineHex: String,
    val isDark: Boolean
) {
    WARM_PARCHMENT(
        displayName = "Warm Parchment",
        subtitle = "Soft cream paper",
        pageHex = "FAF7F2",
        inkPrimaryHex = "23201C",
        inkSecondaryHex = "524C44",
        inkMutedHex = "7A7368",
        accentHex = "3B6280",
        calloutBgHex = "EFE9DF",
        hairlineHex = "D8D0C3",
        isDark = false
    ),
    CLASSIC_PRINT(
        displayName = "Classic Print",
        subtitle = "Crisp white page",
        pageHex = "FFFFFF",
        inkPrimaryHex = "18181B",
        inkSecondaryHex = "46464D",
        inkMutedHex = "71717A",
        accentHex = "2B4F6B",
        calloutBgHex = "F3F5F8",
        hairlineHex = "DCDFE4",
        isDark = false
    ),
    NIGHT_VELLUM(
        displayName = "Night Vellum",
        subtitle = "Deep sanctuary dark",
        pageHex = "0E1320",
        inkPrimaryHex = "EFEBE3",
        inkSecondaryHex = "C0BBB0",
        inkMutedHex = "8A93A6",
        accentHex = "8CB4D8",
        calloutBgHex = "192235",
        hairlineHex = "283247",
        isDark = true
    );

    fun pageColorInt(): Int = parseHexColor(pageHex)
    fun inkPrimaryInt(): Int = parseHexColor(inkPrimaryHex)
    fun inkSecondaryInt(): Int = parseHexColor(inkSecondaryHex)
    fun inkMutedInt(): Int = parseHexColor(inkMutedHex)
    fun accentInt(): Int = parseHexColor(accentHex)
    fun calloutBgInt(): Int = parseHexColor(calloutBgHex)
    fun hairlineInt(): Int = parseHexColor(hairlineHex)

    fun highlightHex(tone: HighlightTone): String = if (isDark) {
        when (tone) {
            HighlightTone.WARM_AMBER -> "4E4122"
            HighlightTone.SOFT_BLUE -> "233952"
            HighlightTone.SAGE -> "264030"
            HighlightTone.ROSE -> "482A33"
        }
    } else {
        when (tone) {
            HighlightTone.WARM_AMBER -> "F9EBB8"
            HighlightTone.SOFT_BLUE -> "DCEAF7"
            HighlightTone.SAGE -> "DCECE0"
            HighlightTone.ROSE -> "F6DCE0"
        }
    }

    fun highlightColorInt(tone: HighlightTone): Int = parseHexColor(highlightHex(tone))

    companion object {
        fun parseHexColor(hex6: String): Int {
            val clean = hex6.removePrefix("#")
            val rgb = clean.toLong(16).toInt()
            return (0xFF shl 24) or (rgb and 0x00FFFFFF)
        }
    }
}

data class ExportNotePayload(
    val mode: NoteMode,
    val title: String,
    val speaker: String,
    val series: String,
    val churchOrEvent: String,
    val passage: String,
    val keyVerse: String,
    val tags: List<String>,
    val sections: Map<String, String>,
    val document: RichDocument,
    val imageFiles: List<File>,
    val updatedAtEpochMs: Long,
    val dateLabel: String,
    val verseQuoteText: String? = null
)

object ExportFileHelper {

    private const val EXPORTS_DIR_NAME = "exports"

    fun exportsDir(context: Context): File {
        val dir = File(context.applicationContext.cacheDir, EXPORTS_DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun sanitizedBaseName(title: String, mode: NoteMode): String {
        val raw = title.trim().ifBlank { "link_${mode.shortLabel.lowercase(Locale.US)}_note" }
        val cleaned = raw
            .replace(Regex("[^A-Za-z0-9 _-]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .take(48)
        return cleaned.ifBlank { "link_note" }
    }

    fun createTempExportFile(context: Context, baseName: String, extension: String): File {
        val safeExt = extension.trimStart('.')
        val dir = exportsDir(context)
        // Clear old temp files (> 6 hours) to keep app cache tiny
        val cutoff = System.currentTimeMillis() - 6L * 60L * 60L * 1000L
        dir.listFiles()?.forEach { file ->
            if (file.isFile && file.lastModified() < cutoff) {
                runCatching { file.delete() }
            }
        }
        return File(dir, "${baseName}_${System.currentTimeMillis()}.$safeExt")
    }

    fun fileProviderUri(context: Context, file: File): Uri {
        val authority = "${context.packageName}.fileprovider"
        return FileProvider.getUriForFile(context, authority, file)
    }

    fun decodeDownsampledBitmap(file: File, maxDimPx: Int): Bitmap? {
        if (!file.exists() || file.length() <= 0L) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sample = 1
            val largest = max(bounds.outWidth, bounds.outHeight)
            while (largest / sample > maxDimPx * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
            val decodedLargest = max(decoded.width, decoded.height)
            if (decodedLargest > maxDimPx) {
                val ratio = maxDimPx.toFloat() / decodedLargest.toFloat()
                val targetW = (decoded.width * ratio).toInt().coerceAtLeast(1)
                val targetH = (decoded.height * ratio).toInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                if (scaled !== decoded) decoded.recycle()
                scaled
            } else {
                decoded
            }
        }.getOrNull()
    }
}
