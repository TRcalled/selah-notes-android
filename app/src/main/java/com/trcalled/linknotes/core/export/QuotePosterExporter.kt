package com.trcalled.linknotes.core.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.trcalled.linknotes.R
import com.trcalled.linknotes.core.richtext.RichTextEditorEngine
import java.io.OutputStream

/**
 * Renders a serene 1080×1350 (4:5 portrait) editorial Scripture / takeaway quote poster PNG
 * using our bundled Newsreader & Plus Jakarta Sans typefaces and the selected export theme.
 */
object QuotePosterExporter {

    private const val WIDTH = 1080
    private const val HEIGHT = 1350
    private const val MARGIN = 104f

    fun exportToStream(
        context: Context,
        payload: ExportNotePayload,
        theme: DocumentExportTheme,
        outputStream: OutputStream
    ) {
        val serifRegular = runCatching { ResourcesCompat.getFont(context, R.font.newsreader_regular) }
            .getOrNull() ?: Typeface.SERIF
        val serifItalic = runCatching { ResourcesCompat.getFont(context, R.font.newsreader_italic) }
            .getOrNull() ?: Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        val sansMedium = runCatching { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_medium) }
            .getOrNull() ?: Typeface.SANS_SERIF
        val sansRegular = runCatching { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_regular) }
            .getOrNull() ?: Typeface.SANS_SERIF

        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)

            // Full-bleed paper background
            canvas.drawColor(theme.pageColorInt())

            // Delicate inner editorial border frame
            val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
                color = theme.hairlineInt()
            }
            canvas.drawRoundRect(RectF(56f, 56f, WIDTH - 56f, HEIGHT - 56f), 28f, 28f, framePaint)

            // Select main quote text: key verse BSB text > first >> callout > title / snippet
            val firstTakeaway = RichTextEditorEngine.extractTakeaways(payload.document).firstOrNull()
            val quoteText = when {
                !payload.verseQuoteText.isNullOrBlank() -> "“${payload.verseQuoteText.trim()}”"
                !firstTakeaway.isNullOrBlank() -> "“$firstTakeaway”"
                payload.title.isNotBlank() -> payload.title.trim()
                else -> payload.document.blocks.firstOrNull { it.text.isNotBlank() }?.text?.take(220)
                    ?: "Life Is Nothing without the King."
            }

            // Kicker
            val kickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentInt()
                textSize = 24f
                typeface = sansMedium
                letterSpacing = 0.14f
                textAlign = Paint.Align.CENTER
            }
            val kickerLabel = when {
                !payload.verseQuoteText.isNullOrBlank() && payload.keyVerse.isNotBlank() ->
                    payload.keyVerse.uppercase()
                !firstTakeaway.isNullOrBlank() -> "KEY TAKEAWAY"
                else -> payload.mode.shortLabel.uppercase()
            }
            canvas.drawText(kickerLabel, WIDTH / 2f, 210f, kickerPaint)

            // Subtle accent mark rule under kicker
            val accentLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentInt()
                strokeWidth = 2.4f
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawLine(WIDTH / 2f - 44f, 240f, WIDTH / 2f + 44f, 240f, accentLine)

            // Auto-sized Newsreader quote block centered vertically
            val maxQuoteWidth = WIDTH - (MARGIN * 2f)
            val fontSize = when {
                quoteText.length > 260 -> 40f
                quoteText.length > 160 -> 48f
                quoteText.length > 90 -> 56f
                else -> 64f
            }
            val lineHeight = fontSize * 1.42f
            val quoteTypeface = if (!payload.verseQuoteText.isNullOrBlank() || !firstTakeaway.isNullOrBlank()) {
                serifItalic
            } else {
                serifRegular
            }
            val lines = wrapText(quoteText.take(380), quoteTypeface, fontSize, maxQuoteWidth)
            val blockHeight = lines.size * lineHeight
            var y = ((HEIGHT - blockHeight) / 2f) + fontSize * 0.4f

            val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.inkPrimaryInt()
                textSize = fontSize
                typeface = quoteTypeface
                textAlign = Paint.Align.CENTER
            }
            lines.forEach { line ->
                canvas.drawText(line, WIDTH / 2f, y, quotePaint)
                y += lineHeight
            }

            // Secondary attribution (speaker / passage / date)
            val attrLines = listOfNotNull(
                payload.title.takeIf { it.isNotBlank() && it != quoteText.trim('“', '”') },
                listOfNotNull(
                    payload.speaker.takeIf { it.isNotBlank() },
                    payload.passage.takeIf { it.isNotBlank() },
                    payload.dateLabel.takeIf { it.isNotBlank() }
                ).joinToString("  ·  ").takeIf { it.isNotBlank() }
            )
            val attrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.inkSecondaryInt()
                textSize = 27f
                typeface = sansRegular
                textAlign = Paint.Align.CENTER
            }
            var attrY = HEIGHT - 280f
            attrLines.forEach { line ->
                canvas.drawText(line.take(64), WIDTH / 2f, attrY, attrPaint)
                attrY += 38f
            }

            // Bottom brand sign-off with calligraphic ∫
            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.inkPrimaryInt()
                textSize = 36f
                typeface = serifRegular
                letterSpacing = 0.16f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("L∫NK", WIDTH / 2f, HEIGHT - 154f, brandPaint)

            val taglinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.inkMutedInt()
                textSize = 21f
                typeface = sansRegular
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Life Is Nothing without the King", WIDTH / 2f, HEIGHT - 116f, taglinePaint)

            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        } finally {
            bitmap.recycle()
        }
    }

    private fun wrapText(text: String, typeface: Typeface, textSize: Float, maxWidth: Float): List<String> {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            this.textSize = textSize
        }
        val words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val lines = mutableListOf<String>()
        var current = StringBuilder()

        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (current.isNotEmpty() && paint.measureText(candidate) > maxWidth) {
                lines += current.toString()
                current = StringBuilder(word)
            } else {
                if (current.isNotEmpty()) current.append(' ')
                current.append(word)
            }
        }
        if (current.isNotEmpty()) lines += current.toString()
        return lines
    }
}
