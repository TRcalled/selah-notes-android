package com.trcalled.linknotes.core.media

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Compresses and manages note-attached images strictly inside app-private filesDir/images/.
 * Enforces safe canonical filename validation to prevent path traversal.
 */
object LocalImageStorage {

    private const val IMAGES_DIR_NAME = "images"
    private const val CAMERA_CACHE_DIR_NAME = "camera"
    private const val MAX_DIMENSION_PX = 1600
    private const val JPEG_QUALITY = 82
    private const val MAX_SINGLE_FILE_BYTES = 12L * 1024L * 1024L

    fun imagesDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, IMAGES_DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun cameraCacheDir(context: Context): File {
        val dir = File(context.applicationContext.cacheDir, CAMERA_CACHE_DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun sanitizeFileName(rawName: String): String? {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.contains('/') || trimmed.contains('\\') || trimmed.contains("..")) return null
        val allowed = Regex("^[A-Za-z0-9._-]+$")
        return if (allowed.matches(trimmed)) trimmed else null
    }

    fun resolveImageFile(context: Context, fileName: String): File? {
        val safe = sanitizeFileName(fileName) ?: return null
        val baseDir = imagesDir(context).canonicalFile
        val target = File(baseDir, safe).canonicalFile
        if (!target.path.startsWith(baseDir.path + File.separator)) return null
        return target
    }

    fun hasValidImage(context: Context, fileNames: List<String>): Boolean {
        return fileNames.any { name ->
            val file = resolveImageFile(context, name)
            file != null && file.exists() && file.isFile && file.length() > 0L
        }
    }

    fun fileProviderUri(context: Context, file: File): Uri {
        val authority = "${context.packageName}.fileprovider"
        return FileProvider.getUriForFile(context, authority, file)
    }

    fun createCameraCaptureFile(context: Context): File {
        val fileName = "cam_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg"
        return File(cameraCacheDir(context), fileName)
    }

    suspend fun importAndCompressUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        val resolver = appCtx.contentResolver

        // Pass 1: inspect dimensions without allocating full bitmap
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching {
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
        }.onFailure { return@withContext null }

        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return@withContext null

        val sampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, MAX_DIMENSION_PX)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val rawBitmap = runCatching {
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }.getOrNull() ?: return@withContext null

        val oriented = rotateIfNeeded(appCtx, uri, rawBitmap)
        if (oriented !== rawBitmap) rawBitmap.recycle()

        val scaled = scaleDownIfNeeded(oriented, MAX_DIMENSION_PX)
        if (scaled !== oriented) oriented.recycle()

        val targetName = "img_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg"
        val targetFile = File(imagesDir(appCtx), targetName)

        return@withContext runCatching {
            FileOutputStream(targetFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            }
            if (targetFile.length() in 1L..MAX_SINGLE_FILE_BYTES) targetName else {
                targetFile.delete()
                null
            }
        }.getOrNull().also {
            scaled.recycle()
        }
    }

    suspend fun pasteImageFromClipboard(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
        val clip = clipboard.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        for (i in 0 until clip.itemCount) {
            val uri = clip.getItemAt(i).uri ?: continue
            val mime = context.contentResolver.getType(uri).orEmpty()
            if (mime.startsWith("image/") || Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val saved = importAndCompressUri(context, uri)
                if (saved != null) return saved
            }
        }
        return null
    }

    fun deleteImage(context: Context, fileName: String) {
        val file = resolveImageFile(context, fileName) ?: return
        runCatching { if (file.exists()) file.delete() }
    }

    fun cleanupUnusedImages(context: Context, referencedFileNames: Set<String>) {
        val dir = imagesDir(context)
        dir.listFiles()?.forEach { file ->
            if (file.isFile && file.name !in referencedFileNames) {
                runCatching { file.delete() }
            }
        }
    }

    suspend fun decodeThumbnail(context: Context, fileName: String, maxPx: Int = 420): Bitmap? =
        withContext(Dispatchers.IO) {
            val file = resolveImageFile(context, fileName) ?: return@withContext null
            if (!file.exists()) return@withContext null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxPx)
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        val largest = max(width, height)
        while (largest / sample > maxDim * 2) {
            sample *= 2
        }
        return sample
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val newW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val newH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    private fun rotateIfNeeded(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = android.media.ExifInterface(stream)
                exif.getAttributeInt(
                    android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL
                )
            }
        }.getOrNull() ?: android.media.ExifInterface.ORIENTATION_NORMAL

        val degrees = when (orientation) {
            android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
