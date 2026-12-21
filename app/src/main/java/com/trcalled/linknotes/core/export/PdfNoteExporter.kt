package com.trcalled.linknotes.core.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.res.ResourcesCompat
import com.trcalled.linknotes.R
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.richtext.HighlightTone
import com.trcalled.linknotes.core.richtext.RichBlock
import com.trcalled.linknotes.core.richtext.RichBlockType
import com.trcalled.linknotes.core.richtext.RichSpan
import com.trcalled.linknotes.core.richtext.RichTextEditorEngine
import com.trcalled.linknotes.core.richtext.SpanStyleKind
import java.io.OutputStream

/**
 * Native android.graphics.pdf.PdfDocument exporter featuring bundled Newsreader,
 * Plus Jakarta Sans, and JetBrains Mono typography, themed page backgrounds, live
 * inline spans, headings, callouts, checklists, dividers, downsampled photos, and
 * clean multi-page pagination.
 */
object PdfNoteExporter {

    private const val PAGE_WIDTH = 595 // A4 width @ 72pt
    private const val PAGE_HEIGHT = 842 // A4 height @ 72pt
    private const val MARGIN_H = 52f
    private const val MARGIN_TOP = 54f
    private const val MARGIN_BOTTOM = 58f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_H * 2f)

    private class BundledFonts(context: Context) {
        val serifRegular: Typeface = load(context, R.font.newsreader_regular, Typeface.SERIF)
        val serifSemiBold: Typeface = load(context, R.font.newsreader_semibold, Typeface.SERIF)
        val serifItalic: Typeface = load(context, R.font.newsreader_italic, Typeface.create(Typeface.SERIF, Typeface.ITALIC))
        val serifMediumItalic: Typeface = load(context, R.font.newsreader_medium_italic, serifItalic)
        val sansRegular: Typeface = load(context, R.font.plus_jakarta_sans_regular, Typeface.SANS_SERIF)
        val sansMedium: Typeface = load(context, R.font.plus_jakarta_sans_medium, sansRegular)
        val sansBold: Typeface = load(context, R.font.plus_jakarta_sans_bold, Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD))
        val sansItalic: Typeface = load(context, R.font.plus_jakarta_sans_italic, Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC))
        val sansBoldItalic: Typeface = Typeface.create(sansBold, Typeface.ITALIC)
        val monoRegular: Typeface = load(context, R.font.jetbrains_mono_regular, Typeface.MONOSPACE)

        private fun load(context: Context, resId: Int, fallback: Typeface): Typeface =
            runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull() ?: fallback

        fun resolve(useSerif: Boolean, useMono: Boolean, bold: Boolean, italic: Boolean): Typeface = when {
            useMono -> monoRegular
            useSerif && bold && italic -> serifMediumItalic
            useSerif && bold -> serifSemiBold
            useSerif && italic -> serifItalic
            useSerif -> serifRegular
            bold && italic -> sansBoldItalic
            bold -> sansBold
            italic -> sansItalic
            else -> sansRegular
        }
    }

    private data class StyledPiece(
        val text: String,
        val bold: Boolean,
        val italic: Boolean,
        val underline: Boolean,
        val strike: Boolean,
        val isVerse: Boolean,
        val highlight: HighlightTone?
    )

    private data class WrappedLine(
        val pieces: List<StyledPiece>,
        val maxHeight: Float
    )

    fun exportToStream(
        context: Context,
        payload: ExportNotePayload,
        theme: DocumentExportTheme,
        outputStream: OutputStream
    ) {
        val fonts = BundledFonts(context)
        val safeDoc = payload.document.normalized()
        val numberedLabels = RichTextEditorEngine.computeNumberedLabels(safeDoc.blocks)
        val pdf = PdfDocument()

        var pageNumber = 1
        var page = startThemedPage(pdf, pageNumber, theme, fonts)
        var canvas = page.canvas
        var y = MARGIN_TOP

        fun newPage() {
            pdf.finishPage(page)
            pageNumber++
            page = startThemedPage(pdf, pageNumber, theme, fonts)
            canvas = page.canvas
            y = MARGIN_TOP
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - MARGIN_BOTTOM) {
                newPage()
            }
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Header: brand + mode kicker
        val kickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentInt()
            textSize = 9.2f
            typeface = fonts.sansBold
            letterSpacing = 0.08f
        }
        canvas.drawText("L∫NK  ·  ${payload.mode.displayName.uppercase()}", MARGIN_H, y + 10f, kickerPaint)
        y += 26f

        // Title wrapped with Newsreader
        val displayTitle = payload.title.ifBlank { "Untitled ${payload.mode.shortLabel}" }
        val titleLines = wrapPlainText(displayTitle, fonts.serifSemiBold, 24f, CONTENT_WIDTH)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.inkPrimaryInt()
            textSize = 24f
            typeface = fonts.serifSemiBold
        }
        titleLines.forEach { line ->
            ensureSpace(30f)
            canvas.drawText(line, MARGIN_H, y + 20f, titlePaint)
            y += 29f
        }
        y += 4f

        // Metadata rows
        val metaParts = listOfNotNull(
            payload.dateLabel.takeIf { it.isNotBlank() },
            payload.passage.takeIf { it.isNotBlank() }?.let { "Passage: $it" },
            payload.speaker.takeIf { it.isNotBlank() }?.let { "Speaker: $it" },
            payload.series.takeIf { it.isNotBlank() }?.let {
                "${if (payload.mode == NoteMode.CONFERENCE) "Track" else "Series"}: $it"
            },
            payload.churchOrEvent.takeIf { it.isNotBlank() }
        )
        if (metaParts.isNotEmpty()) {
            val metaLines = wrapPlainText(metaParts.joinToString("  ·  "), fonts.sansRegular, 9.5f, CONTENT_WIDTH)
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.inkSecondaryInt()
                textSize = 9.5f
                typeface = fonts.sansRegular
            }
            metaLines.forEach { line ->
                ensureSpace(14f)
                canvas.drawText(line, MARGIN_H, y + 9f, metaPaint)
                y += 14f
            }
        }
        if (payload.keyVerse.isNotBlank()) {
            val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentInt()
                textSize = 10f
                typeface = fonts.sansMedium
            }
            val keyLines = wrapPlainText("Key Verse: ${payload.keyVerse}", fonts.sansMedium, 10f, CONTENT_WIDTH)
            keyLines.forEach { line ->
                ensureSpace(15f)
                canvas.drawText(line, MARGIN_H, y + 10f, keyPaint)
                y += 15f
            }
        }
        if (payload.tags.isNotEmpty()) {
            val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.inkMutedInt()
                textSize = 8.8f
                typeface = fonts.sansRegular
            }
            val tagLines = wrapPlainText(payload.tags.joinToString("  ") { "#$it" }, fonts.sansRegular, 8.8f, CONTENT_WIDTH)
            tagLines.forEach { line ->
                ensureSpace(13f)
                canvas.drawText(line, MARGIN_H, y + 9f, tagPaint)
                y += 13f
            }
        }

        y += 8f
        drawIntegralDivider(canvas, y, theme, fonts)
        y += 16f

        // Structured SOAP / Mode sections
        val filledSections = payload.sections.filterValues { it.isNotBlank() }
        if (filledSections.isNotEmpty()) {
            val secLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentInt()
                textSize = 9.5f
                typeface = fonts.sansBold
            }
            val secBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.inkPrimaryInt()
                textSize = 10.8f
                typeface = fonts.sansRegular
            }
            filledSections.forEach { (label, content) ->
                ensureSpace(24f)
                canvas.drawText(label, MARGIN_H, y + 10f, secLabelPaint)
                y += 16f
                content.replace("\r\n", "\n").split("\n").forEach { rawLine ->
                    val lines = wrapPlainText(rawLine, fonts.sansRegular, 10.8f, CONTENT_WIDTH)
                    lines.forEach { line ->
                        ensureSpace(16f)
                        canvas.drawText(line, MARGIN_H, y + 11f, secBodyPaint)
                        y += 16f
                    }
                }
                y += 8f
            }
            drawIntegralDivider(canvas, y, theme, fonts)
            y += 14f
        }

        // Rich document blocks
        safeDoc.blocks.forEach { block ->
            if (block.type == RichBlockType.DIVIDER) {
                ensureSpace(24f)
                y += 8f
                drawIntegralDivider(canvas, y, theme, fonts)
                y += 16f
                return@forEach
            }

            val indentPt = (block.indent.coerceIn(0, RichBlock.MAX_INDENT) * 18f)
            val isHeading1 = block.type == RichBlockType.HEADING_1
            val isHeading2 = block.type == RichBlockType.HEADING_2
            val isCallout = block.type == RichBlockType.CALLOUT
            val isCheckbox = block.type == RichBlockType.CHECKBOX
            val isBullet = block.type == RichBlockType.BULLET
            val isNumbered = block.type == RichBlockType.NUMBERED
            val isOutlineMono = payload.mode == NoteMode.OUTLINE && block.type == RichBlockType.PARAGRAPH

            val fontSize = when {
                isHeading1 -> 17.5f
                isHeading2 -> 13.8f
                isCallout -> 11.4f
                else -> 11f
            }
            val lineHeight = when {
                isHeading1 -> 24f
                isHeading2 -> 19.5f
                isCallout -> 18f
                else -> 17f
            }
            val gutterWidth = when {
                isBullet -> 14f
                isNumbered -> 20f
                isCheckbox -> 18f
                isCallout -> 14f
                else -> 0f
            }
            val extraRightPad = if (isCallout) 10f else 0f
            val blockLeft = MARGIN_H + indentPt
            val textLeft = blockLeft + gutterWidth
            val maxTextWidth = (CONTENT_WIDTH - indentPt - gutterWidth - extraRightPad).coerceAtLeast(120f)

            if (isHeading1) y += 8f
            if (isHeading2) y += 5f

            val lines = layoutStyledLines(
                block = block,
                fonts = fonts,
                useSerif = isHeading1 || isHeading2 || isCallout,
                useMono = isOutlineMono,
                defaultBold = isHeading1 || isHeading2,
                defaultItalic = isCallout,
                fontSize = fontSize,
                lineHeight = lineHeight,
                maxWidth = maxTextWidth
            )

            // Handle empty paragraph cleanly
            if (lines.isEmpty()) {
                ensureSpace(lineHeight * 0.6f)
                y += lineHeight * 0.6f
                return@forEach
            }

            if (isCallout) {
                val totalCalloutH = (lines.size * lineHeight) + 16f
                if (totalCalloutH < (PAGE_HEIGHT - MARGIN_TOP - MARGIN_BOTTOM) &&
                    y + totalCalloutH > PAGE_HEIGHT - MARGIN_BOTTOM
                ) {
                    newPage()
                }
                val rect = RectF(blockLeft, y, MARGIN_H + CONTENT_WIDTH, y + totalCalloutH)
                bgPaint.color = theme.calloutBgInt()
                canvas.drawRoundRect(rect, 6f, 6f, bgPaint)

                bgPaint.color = theme.accentInt()
                canvas.drawRoundRect(
                    RectF(blockLeft, y + 6f, blockLeft + 3f, y + totalCalloutH - 6f),
                    2f, 2f, bgPaint
                )
                y += 8f
            }

            lines.forEachIndexed { lineIdx, wrappedLine ->
                ensureSpace(lineHeight + 2f)

                if (lineIdx == 0) {
                    when {
                        isBullet -> {
                            val glyph = if (block.indent == 0) "•" else if (block.indent == 1) "◦" else "▪"
                            val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = theme.accentInt()
                                textSize = fontSize
                                typeface = fonts.sansBold
                            }
                            canvas.drawText(glyph, blockLeft + 2f, y + fontSize, markerPaint)
                        }
                        isNumbered -> {
                            val label = numberedLabels[block.id] ?: "1."
                            val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = theme.accentInt()
                                textSize = fontSize - 0.5f
                                typeface = fonts.sansMedium
                            }
                            canvas.drawText(label, blockLeft, y + fontSize, markerPaint)
                        }
                        isCheckbox -> {
                            val boxSize = 9.5f
                            val top = y + (lineHeight - boxSize) / 2f - 1.5f
                            val boxRect = RectF(blockLeft + 1f, top, blockLeft + 1f + boxSize, top + boxSize)
                            if (block.checked) {
                                bgPaint.style = Paint.Style.FILL
                                bgPaint.color = theme.accentInt()
                                canvas.drawRoundRect(boxRect, 2f, 2f, bgPaint)
                                val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                    color = theme.pageColorInt()
                                    strokeWidth = 1.4f
                                    style = Paint.Style.STROKE
                                    strokeCap = Paint.Cap.ROUND
                                }
                                canvas.drawLine(boxRect.left + 2.2f, boxRect.top + 5f, boxRect.left + 4.1f, boxRect.top + 7f, checkPaint)
                                canvas.drawLine(boxRect.left + 4.1f, boxRect.top + 7f, boxRect.left + 7.5f, boxRect.top + 2.6f, checkPaint)
                            } else {
                                bgPaint.style = Paint.Style.STROKE
                                bgPaint.strokeWidth = 1f
                                bgPaint.color = theme.inkMutedInt()
                                canvas.drawRoundRect(boxRect, 2f, 2f, bgPaint)
                                bgPaint.style = Paint.Style.FILL
                            }
                        }
                    }
                }

                // Draw inline styled pieces
                var drawX = textLeft
                val baselineY = y + fontSize
                wrappedLine.pieces.forEach { piece ->
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textSize = fontSize
                        typeface = fonts.resolve(
                            useSerif = isHeading1 || isHeading2 || isCallout,
                            useMono = isOutlineMono,
                            bold = piece.bold,
                            italic = piece.italic
                        )
                        color = when {
                            isCheckbox && block.checked -> theme.inkMutedInt()
                            piece.isVerse -> theme.accentInt()
                            else -> theme.inkPrimaryInt()
                        }
                    }
                    val pieceWidth = paint.measureText(piece.text)

                    piece.highlight?.let { tone ->
                        bgPaint.style = Paint.Style.FILL
                        bgPaint.color = theme.highlightColorInt(tone)
                        canvas.drawRoundRect(
                            RectF(drawX - 1f, baselineY - fontSize + 0.5f, drawX + pieceWidth + 1f, baselineY + 3f),
                            2f, 2f, bgPaint
                        )
                    }

                    canvas.drawText(piece.text, drawX, baselineY, paint)

                    if (piece.underline || piece.isVerse) {
                        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = if (piece.isVerse) theme.accentInt() else paint.color
                            strokeWidth = 0.7f
                        }
                        canvas.drawLine(drawX, baselineY + 2f, drawX + pieceWidth, baselineY + 2f, linePaint)
                    }
                    if (piece.strike) {
                        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = paint.color
                            strokeWidth = 0.85f
                        }
                        val midY = baselineY - (fontSize * 0.32f)
                        canvas.drawLine(drawX, midY, drawX + pieceWidth, midY, linePaint)
                    }
                    drawX += pieceWidth
                }

                y += lineHeight
            }

            if (isCallout) y += 12f
            else if (isHeading1) y += 4f
            else y += 2.5f
        }

        // Embedded photos (safely downsampled)
        if (payload.imageFiles.isNotEmpty()) {
            ensureSpace(44f)
            y += 10f
            drawIntegralDivider(canvas, y, theme, fonts)
            y += 16f
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.inkMutedInt()
                textSize = 8.8f
                typeface = fonts.sansBold
                letterSpacing = 0.08f
            }
            canvas.drawText("ATTACHED PHOTOS", MARGIN_H, y + 8f, labelPaint)
            y += 18f

            payload.imageFiles.forEach { file ->
                val bmp = ExportFileHelper.decodeDownsampledBitmap(file, maxDimPx = 1080) ?: return@forEach
                try {
                    val maxImgW = CONTENT_WIDTH
                    val maxImgH = 340f
                    val aspect = bmp.height.toFloat() / bmp.width.coerceAtLeast(1).toFloat()
                    var drawW = maxImgW
                    var drawH = drawW * aspect
                    if (drawH > maxImgH) {
                        drawH = maxImgH
                        drawW = drawH / aspect
                    }
                    if (y + drawH + 12f > PAGE_HEIGHT - MARGIN_BOTTOM) {
                        newPage()
                    }
                    val left = MARGIN_H + (CONTENT_WIDTH - drawW) / 2f
                    val dest = RectF(left, y, left + drawW, y + drawH)
                    canvas.drawBitmap(bmp, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))

                    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 0.7f
                        color = theme.hairlineInt()
                    }
                    canvas.drawRect(dest, borderPaint)
                    y += drawH + 14f
                } finally {
                    bmp.recycle()
                }
            }
        }

        pdf.finishPage(page)
        try {
            pdf.writeTo(outputStream)
        } finally {
            pdf.close()
        }
    }

    private fun startThemedPage(
        pdf: PdfDocument,
        pageNumber: Int,
        theme: DocumentExportTheme,
        fonts: BundledFonts
    ): PdfDocument.Page {
        val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        val page = pdf.startPage(info)
        val canvas = page.canvas

        // Full-bleed themed background
        val bg = Paint().apply { color = theme.pageColorInt() }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bg)

        // Quiet footer
        val footerLine = Paint().apply {
            color = theme.hairlineInt()
            strokeWidth = 0.6f
        }
        val footerY = PAGE_HEIGHT - 36f
        canvas.drawLine(MARGIN_H, footerY, PAGE_WIDTH - MARGIN_H, footerY, footerLine)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.inkMutedInt()
            textSize = 8.2f
            typeface = fonts.sansRegular
        }
        canvas.drawText("L∫NK — Life Is Nothing without the King", MARGIN_H, footerY + 14f, footerPaint)
        val pageLabel = "Page $pageNumber"
        val pw = footerPaint.measureText(pageLabel)
        canvas.drawText(pageLabel, PAGE_WIDTH - MARGIN_H - pw, footerY + 14f, footerPaint)

        return page
    }

    private fun drawIntegralDivider(
        canvas: Canvas,
        y: Float,
        theme: DocumentExportTheme,
        fonts: BundledFonts
    ) {
        val center = PAGE_WIDTH / 2f
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.hairlineInt()
            strokeWidth = 0.7f
        }
        canvas.drawLine(MARGIN_H, y, center - 12f, y, linePaint)
        canvas.drawLine(center + 12f, y, PAGE_WIDTH - MARGIN_H, y, linePaint)
        val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.inkMutedInt()
            textSize = 11f
            typeface = fonts.serifRegular
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("∫", center, y + 3.5f, glyphPaint)
    }

    private fun wrapPlainText(text: String, typeface: Typeface, textSize: Float, maxWidth: Float): List<String> {
        if (text.isEmpty()) return emptyList()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            this.textSize = textSize
        }
        val words = text.split(Regex("(?<=\\s)"))
        val lines = mutableListOf<String>()
        var current = StringBuilder()

        for (word in words) {
            val candidate = current.toString() + word
            if (current.isNotEmpty() && paint.measureText(candidate) > maxWidth) {
                lines += current.toString().trimEnd()
                current = StringBuilder(word.trimStart())
            } else {
                current.append(word)
            }
        }
        if (current.isNotEmpty()) lines += current.toString().trimEnd()
        return lines
    }

    private fun layoutStyledLines(
        block: RichBlock,
        fonts: BundledFonts,
        useSerif: Boolean,
        useMono: Boolean,
        defaultBold: Boolean,
        defaultItalic: Boolean,
        fontSize: Float,
        lineHeight: Float,
        maxWidth: Float
    ): List<WrappedLine> {
        val text = block.text
        if (text.isEmpty()) return emptyList()

        val pieces = buildStyledPieces(
            text = text,
            spans = block.spans,
            defaultBold = defaultBold,
            defaultItalic = defaultItalic,
            defaultStrike = block.type == RichBlockType.CHECKBOX && block.checked
        )

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = fontSize }
        val lines = mutableListOf<WrappedLine>()
        var currentLine = mutableListOf<StyledPiece>()
        var currentWidth = 0f

        for (piece in pieces) {
            paint.typeface = fonts.resolve(useSerif, useMono, piece.bold, piece.italic)
            val tokens = piece.text.split(Regex("(?<=\\s)|(?=\\s)"))
            for (tok in tokens) {
                if (tok.isEmpty()) continue
                val tokW = paint.measureText(tok)
                if (currentLine.isNotEmpty() && currentWidth + tokW > maxWidth && !tok.isBlank()) {
                    lines += WrappedLine(currentLine.toList(), lineHeight)
                    currentLine = mutableListOf()
                    currentWidth = 0f
                }
                if (currentLine.isEmpty() && tok.isBlank()) continue
                currentLine += piece.copy(text = tok)
                currentWidth += tokW
            }
        }
        if (currentLine.isNotEmpty()) {
            lines += WrappedLine(currentLine.toList(), lineHeight)
        }
        return lines
    }

    private fun buildStyledPieces(
        text: String,
        spans: List<RichSpan>,
        defaultBold: Boolean,
        defaultItalic: Boolean,
        defaultStrike: Boolean
    ): List<StyledPiece> {
        val safeSpans = spans.mapNotNull { it.clampedTo(text.length) }
        val boundaries = sortedSetOf(0, text.length)
        safeSpans.forEach {
            boundaries += it.start
            boundaries += it.end
        }
        val points = boundaries.toList()
        val pieces = mutableListOf<StyledPiece>()

        for (i in 0 until points.size - 1) {
            val s = points[i]
            val e = points[i + 1]
            if (s >= e) continue
            var bold = defaultBold
            var italic = defaultItalic
            var underline = false
            var strike = defaultStrike
            var isVerse = false
            var highlight: HighlightTone? = null

            for (span in safeSpans) {
                if (span.start <= s && span.end >= e) {
                    when (span.kind) {
                        SpanStyleKind.BOLD -> bold = true
                        SpanStyleKind.ITALIC -> italic = true
                        SpanStyleKind.UNDERLINE -> underline = true
                        SpanStyleKind.STRIKETHROUGH -> strike = true
                        SpanStyleKind.VERSE_REF -> isVerse = true
                        SpanStyleKind.HIGHLIGHT -> highlight = span.highlight
                    }
                }
            }
            pieces += StyledPiece(
                text = text.substring(s, e),
                bold = bold,
                italic = italic,
                underline = underline,
                strike = strike,
                isVerse = isVerse,
                highlight = highlight
            )
        }
        return pieces
    }
}
