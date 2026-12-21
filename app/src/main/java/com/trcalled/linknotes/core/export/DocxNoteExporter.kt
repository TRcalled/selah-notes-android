package com.trcalled.linknotes.core.export

import android.graphics.Bitmap
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.richtext.HighlightTone
import com.trcalled.linknotes.core.richtext.RichBlock
import com.trcalled.linknotes.core.richtext.RichBlockType
import com.trcalled.linknotes.core.richtext.RichDocument
import com.trcalled.linknotes.core.richtext.RichSpan
import com.trcalled.linknotes.core.richtext.SpanStyleKind
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Embedded image payload passed into the pure-Kotlin OOXML .docx archive builder.
 */
data class DocxEmbeddedImage(
    val fileName: String,
    val contentType: String,
    val extension: String,
    val bytes: ByteArray,
    val widthPx: Int,
    val heightPx: Int
)

/**
 * Pure lightweight Kotlin OOXML (.docx) exporter built directly on ZipOutputStream.
 * Zero Apache POI dependency; produces valid, styled archives compatible with
 * Google Docs and Microsoft Word.
 */
object DocxNoteExporter {

    private const val MAX_IMAGE_WIDTH_EMU = 5_486_400L // ~6.0 inches inside standard 1-inch margins
    private const val MAX_IMAGE_HEIGHT_EMU = 6_400_800L // ~7.0 inches max height

    /**
     * Convenience Android helper: safely downsamples attached photos and writes the .docx stream.
     */
    fun exportToStream(
        payload: ExportNotePayload,
        theme: DocumentExportTheme,
        outputStream: OutputStream
    ) {
        val embeddedImages = payload.imageFiles.mapIndexedNotNull { idx, file ->
            fileToEmbeddedImage(file, idx + 1)
        }
        writeDocxArchive(
            payload = payload,
            theme = theme,
            images = embeddedImages,
            outputStream = outputStream
        )
    }

    /**
     * Pure JVM entry point (fully unit-testable with zero Android dependencies).
     */
    fun writeDocxArchive(
        payload: ExportNotePayload,
        theme: DocumentExportTheme,
        images: List<DocxEmbeddedImage>,
        outputStream: OutputStream
    ) {
        val safeDoc = payload.document.normalized()

        ZipOutputStream(outputStream).use { zip ->
            writeEntry(zip, "[Content_Types].xml", buildContentTypesXml(images))
            writeEntry(zip, "_rels/.rels", buildRootRelsXml())
            writeEntry(zip, "word/_rels/document.xml.rels", buildDocumentRelsXml(images))
            writeEntry(zip, "word/settings.xml", buildSettingsXml())
            writeEntry(zip, "word/styles.xml", buildStylesXml(theme))
            writeEntry(zip, "word/numbering.xml", buildNumberingXml(theme))
            writeEntry(zip, "word/document.xml", buildDocumentXml(payload, safeDoc, theme, images))

            images.forEachIndexed { idx, img ->
                val mediaPath = "word/media/image${idx + 1}.${img.extension}"
                zip.putNextEntry(ZipEntry(mediaPath))
                zip.write(img.bytes)
                zip.closeEntry()
            }
        }
    }

    private fun fileToEmbeddedImage(file: File, index: Int): DocxEmbeddedImage? {
        val bitmap = ExportFileHelper.decodeDownsampledBitmap(file, maxDimPx = 1280) ?: return null
        return try {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 84, out)
            val bytes = out.toByteArray()
            if (bytes.isEmpty()) null else DocxEmbeddedImage(
                fileName = "image$index.jpg",
                contentType = "image/jpeg",
                extension = "jpg",
                bytes = bytes,
                widthPx = bitmap.width.coerceAtLeast(1),
                heightPx = bitmap.height.coerceAtLeast(1)
            )
        } finally {
            bitmap.recycle()
        }
    }

    private fun writeEntry(zip: ZipOutputStream, name: String, xml: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(xml.toByteArray(StandardCharsets.UTF_8))
        zip.closeEntry()
    }

    /**
     * Strict XML 1.0 escaping for text & attribute values; also strips disallowed control chars.
     */
    fun xmlEscape(input: String): String {
        if (input.isEmpty()) return ""
        val sb = StringBuilder(input.length + 16)
        for (ch in input) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&apos;")
                '\t', '\n', '\r' -> sb.append(ch)
                else -> {
                    if (ch.code >= 0x20 || ch == '\n' || ch == '\r' || ch == '\t') {
                        sb.append(ch)
                    }
                }
            }
        }
        return sb.toString()
    }

    private fun buildContentTypesXml(images: List<DocxEmbeddedImage>): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""")
        append("""<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""")
        append("""<Default Extension="xml" ContentType="application/xml"/>""")
        val distinctImageTypes = images.map { it.extension.lowercase() to it.contentType }.distinct()
        distinctImageTypes.forEach { (ext, contentType) ->
            append("""<Default Extension="${xmlEscape(ext)}" ContentType="${xmlEscape(contentType)}"/>""")
        }
        append("""<Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>""")
        append("""<Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>""")
        append("""<Override PartName="/word/numbering.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.numbering+xml"/>""")
        append("""<Override PartName="/word/settings.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.settings+xml"/>""")
        append("""</Types>""")
    }

    private fun buildRootRelsXml(): String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""" +
            """<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>""" +
            """</Relationships>"""

    private fun buildDocumentRelsXml(images: List<DocxEmbeddedImage>): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
        append("""<Relationship Id="rIdStyles" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>""")
        append("""<Relationship Id="rIdNumbering" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/numbering" Target="numbering.xml"/>""")
        append("""<Relationship Id="rIdSettings" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/settings" Target="settings.xml"/>""")
        images.forEachIndexed { idx, img ->
            val relId = "rIdImg${idx + 1}"
            val target = "media/image${idx + 1}.${img.extension}"
            append("""<Relationship Id="$relId" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="${xmlEscape(target)}"/>""")
        }
        append("""</Relationships>""")
    }

    private fun buildSettingsXml(): String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<w:settings xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">""" +
            """<w:displayBackgroundShape/>""" +
            """<w:defaultTabStop w:val="720"/>""" +
            """</w:settings>"""

    private fun buildStylesXml(theme: DocumentExportTheme): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">""")
        append("""<w:docDefaults><w:rPrDefault><w:rPr>""")
        append("""<w:rFonts w:ascii="Plus Jakarta Sans" w:hAnsi="Plus Jakarta Sans" w:cs="Calibri"/>""")
        append("""<w:sz w:val="22"/><w:szCs w:val="22"/>""")
        append("""<w:color w:val="${theme.inkPrimaryHex}"/>""")
        append("""</w:rPr></w:rPrDefault></w:docDefaults>""")

        append("""<w:style w:type="paragraph" w:default="1" w:styleId="Normal">""")
        append("""<w:name w:val="Normal"/>""")
        append("""<w:pPr><w:spacing w:after="100" w:line="300" w:lineRule="auto"/></w:pPr>""")
        append("""<w:rPr><w:color w:val="${theme.inkPrimaryHex}"/><w:sz w:val="22"/><w:szCs w:val="22"/></w:rPr>""")
        append("""</w:style>""")

        append("""<w:style w:type="paragraph" w:styleId="Heading1">""")
        append("""<w:name w:val="heading 1"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/>""")
        append("""<w:pPr><w:keepNext/><w:spacing w:before="280" w:after="100"/></w:pPr>""")
        append("""<w:rPr><w:rFonts w:ascii="Georgia" w:hAnsi="Georgia"/><w:b/><w:color w:val="${theme.inkPrimaryHex}"/><w:sz w:val="36"/><w:szCs w:val="36"/></w:rPr>""")
        append("""</w:style>""")

        append("""<w:style w:type="paragraph" w:styleId="Heading2">""")
        append("""<w:name w:val="heading 2"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/>""")
        append("""<w:pPr><w:keepNext/><w:spacing w:before="220" w:after="80"/></w:pPr>""")
        append("""<w:rPr><w:rFonts w:ascii="Georgia" w:hAnsi="Georgia"/><w:b/><w:color w:val="${theme.inkPrimaryHex}"/><w:sz w:val="28"/><w:szCs w:val="28"/></w:rPr>""")
        append("""</w:style>""")

        append("""<w:style w:type="paragraph" w:styleId="Callout">""")
        append("""<w:name w:val="Quote"/><w:basedOn w:val="Normal"/>""")
        append("""<w:pPr><w:ind w:left="280" w:right="200"/><w:spacing w:before="120" w:after="120" w:line="320" w:lineRule="auto"/>""")
        append("""<w:pBdr><w:left w:val="single" w:sz="18" w:space="12" w:color="${theme.accentHex}"/></w:pBdr>""")
        append("""<w:shd w:val="clear" w:color="auto" w:fill="${theme.calloutBgHex}"/></w:pPr>""")
        append("""<w:rPr><w:rFonts w:ascii="Georgia" w:hAnsi="Georgia"/><w:i/><w:color w:val="${theme.inkPrimaryHex}"/><w:sz w:val="23"/><w:szCs w:val="23"/></w:rPr>""")
        append("""</w:style>""")

        append("""</w:styles>""")
    }

    private fun buildNumberingXml(theme: DocumentExportTheme): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<w:numbering xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">""")

        // AbstractNum 0: Bullet list
        append("""<w:abstractNum w:abstractNumId="0">""")
        val bulletGlyphs = listOf("•", "◦", "▪", "•")
        bulletGlyphs.forEachIndexed { lvl, glyph ->
            val left = 540 + (lvl * 360)
            append("""<w:lvl w:ilvl="$lvl"><w:start w:val="1"/><w:numFmt w:val="bullet"/><w:lvlText w:val="$glyph"/><w:lvlJc w:val="left"/>""")
            append("""<w:pPr><w:ind w:left="$left" w:hanging="260"/></w:pPr>""")
            append("""<w:rPr><w:color w:val="${theme.accentHex}"/></w:rPr></w:lvl>""")
        }
        append("""</w:abstractNum>""")

        // AbstractNum 1: Numbered outline list (1. -> a. -> i.)
        append("""<w:abstractNum w:abstractNumId="1">""")
        val formats = listOf("decimal", "lowerLetter", "lowerRoman", "decimal")
        formats.forEachIndexed { lvl, fmt ->
            val left = 540 + (lvl * 360)
            append("""<w:lvl w:ilvl="$lvl"><w:start w:val="1"/><w:numFmt w:val="$fmt"/><w:lvlText w:val="%${lvl + 1}."/><w:lvlJc w:val="left"/>""")
            append("""<w:pPr><w:ind w:left="$left" w:hanging="300"/></w:pPr>""")
            append("""<w:rPr><w:color w:val="${theme.accentHex}"/></w:rPr></w:lvl>""")
        }
        append("""</w:abstractNum>""")

        append("""<w:num w:numId="1"><w:abstractNumId w:val="0"/></w:num>""")
        append("""<w:num w:numId="2"><w:abstractNumId w:val="1"/></w:num>""")
        append("""</w:numbering>""")
    }

    private fun buildDocumentXml(
        payload: ExportNotePayload,
        doc: RichDocument,
        theme: DocumentExportTheme,
        images: List<DocxEmbeddedImage>
    ): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" """)
        append("""xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" """)
        append("""xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing" """)
        append("""xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" """)
        append("""xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture">""")
        append("""<w:background w:color="${theme.pageHex}"/>""")
        append("""<w:body>""")

        // Brand & mode kicker
        appendSimpleParagraph(
            text = "L∫NK  ·  ${payload.mode.displayName.uppercase()}",
            colorHex = theme.accentHex,
            fontSizeHalfPt = 18,
            bold = true,
            spacingAfter = 60
        )

        // Title
        val displayTitle = payload.title.ifBlank { "Untitled ${payload.mode.shortLabel}" }
        appendSimpleParagraph(
            text = displayTitle,
            colorHex = theme.inkPrimaryHex,
            fontSizeHalfPt = 44,
            fontFamily = "Georgia",
            bold = false,
            spacingAfter = 100
        )

        // Metadata line
        val metaItems = listOfNotNull(
            payload.dateLabel.takeIf { it.isNotBlank() },
            payload.passage.takeIf { it.isNotBlank() }?.let { "Passage: $it" },
            payload.speaker.takeIf { it.isNotBlank() }?.let { "Speaker: $it" },
            payload.series.takeIf { it.isNotBlank() }?.let {
                val label = if (payload.mode == NoteMode.CONFERENCE) "Track" else "Series"
                "$label: $it"
            },
            payload.churchOrEvent.takeIf { it.isNotBlank() }
        )
        if (metaItems.isNotEmpty()) {
            appendSimpleParagraph(
                text = metaItems.joinToString("  ·  "),
                colorHex = theme.inkSecondaryHex,
                fontSizeHalfPt = 20,
                spacingAfter = 60
            )
        }
        if (payload.keyVerse.isNotBlank()) {
            appendSimpleParagraph(
                text = "Key Verse: ${payload.keyVerse}",
                colorHex = theme.accentHex,
                fontSizeHalfPt = 21,
                italic = true,
                spacingAfter = 60
            )
        }
        if (payload.tags.isNotEmpty()) {
            appendSimpleParagraph(
                text = payload.tags.joinToString("  ") { "#$it" },
                colorHex = theme.inkMutedHex,
                fontSizeHalfPt = 18,
                spacingAfter = 80
            )
        }

        // Hairline header separator
        appendDividerParagraph(theme, glyph = "∫")

        // Structured SOAP / Mode sections
        val filledSections = payload.sections.filterValues { it.isNotBlank() }
        if (filledSections.isNotEmpty()) {
            filledSections.forEach { (label, content) ->
                appendSimpleParagraph(
                    text = label,
                    colorHex = theme.accentHex,
                    fontSizeHalfPt = 20,
                    bold = true,
                    spacingBefore = 120,
                    spacingAfter = 40
                )
                content.replace("\r\n", "\n").split("\n").forEach { line ->
                    appendSimpleParagraph(
                        text = line,
                        colorHex = theme.inkPrimaryHex,
                        fontSizeHalfPt = 22,
                        spacingAfter = 60
                    )
                }
            }
            appendDividerParagraph(theme, glyph = "—")
        }

        // Rich body blocks
        doc.blocks.forEach { block ->
            appendRichBlockParagraph(block, theme)
        }

        // Embedded photos
        if (images.isNotEmpty()) {
            appendDividerParagraph(theme, glyph = "∫")
            appendSimpleParagraph(
                text = "ATTACHED PHOTOS",
                colorHex = theme.inkMutedHex,
                fontSizeHalfPt = 17,
                bold = true,
                spacingAfter = 100
            )
            images.forEachIndexed { idx, img ->
                appendImageParagraph(relId = "rIdImg${idx + 1}", imageId = idx + 1, image = img)
            }
        }

        // Quiet footer line
        appendSimpleParagraph(
            text = "— Written in L∫NK (Life Is Nothing without the King)",
            colorHex = theme.inkMutedHex,
            fontSizeHalfPt = 17,
            italic = true,
            spacingBefore = 280,
            spacingAfter = 40,
            align = "center"
        )

        // Page dimensions: A4 (11906 x 16838 twips) with generous 1-inch margins
        append("""<w:sectPr>""")
        append("""<w:pgSz w:w="11906" w:h="16838"/>""")
        append("""<w:pgMar w:top="1080" w:right="1080" w:bottom="1080" w:left="1080" w:header="720" w:footer="720" w:gutter="0"/>""")
        append("""</w:sectPr>""")
        append("""</w:body></w:document>""")
    }

    private fun StringBuilder.appendSimpleParagraph(
        text: String,
        colorHex: String,
        fontSizeHalfPt: Int,
        fontFamily: String = "Plus Jakarta Sans",
        bold: Boolean = false,
        italic: Boolean = false,
        spacingBefore: Int = 0,
        spacingAfter: Int = 80,
        align: String? = null
    ) {
        append("<w:p><w:pPr>")
        if (align != null) append("""<w:jc w:val="$align"/>""")
        append("""<w:spacing w:before="$spacingBefore" w:after="$spacingAfter"/>""")
        append("</w:pPr>")
        append("<w:r><w:rPr>")
        append("""<w:rFonts w:ascii="$fontFamily" w:hAnsi="$fontFamily"/>""")
        if (bold) append("<w:b/>")
        if (italic) append("<w:i/>")
        append("""<w:color w:val="$colorHex"/>""")
        append("""<w:sz w:val="$fontSizeHalfPt"/><w:szCs w:val="$fontSizeHalfPt"/>""")
        append("</w:rPr>")
        append("""<w:t xml:space="preserve">${xmlEscape(text)}</w:t>""")
        append("</w:r></w:p>")
    }

    private fun StringBuilder.appendDividerParagraph(theme: DocumentExportTheme, glyph: String) {
        append("<w:p><w:pPr>")
        append("""<w:jc w:val="center"/>""")
        append("""<w:spacing w:before="140" w:after="160"/>""")
        append("""<w:pBdr><w:bottom w:val="single" w:sz="4" w:space="6" w:color="${theme.hairlineHex}"/></w:pBdr>""")
        append("</w:pPr>")
        append("<w:r><w:rPr>")
        append("""<w:rFonts w:ascii="Georgia" w:hAnsi="Georgia"/>""")
        append("""<w:color w:val="${theme.inkMutedHex}"/>""")
        append("""<w:sz w:val="20"/>""")
        append("""</w:rPr><w:t>${xmlEscape(glyph)}</w:t></w:r></w:p>""")
    }

    private fun StringBuilder.appendRichBlockParagraph(block: RichBlock, theme: DocumentExportTheme) {
        if (block.type == RichBlockType.DIVIDER) {
            appendDividerParagraph(theme, glyph = "∫")
            return
        }

        val indentLevel = block.indent.coerceIn(0, RichBlock.MAX_INDENT)
        val indentTwips = indentLevel * 360

        append("<w:p><w:pPr>")
        when (block.type) {
            RichBlockType.HEADING_1 -> append("""<w:pStyle w:val="Heading1"/>""")
            RichBlockType.HEADING_2 -> append("""<w:pStyle w:val="Heading2"/>""")
            RichBlockType.CALLOUT -> append("""<w:pStyle w:val="Callout"/>""")
            RichBlockType.BULLET -> {
                append("""<w:numPr><w:ilvl w:val="$indentLevel"/><w:numId w:val="1"/></w:numPr>""")
                append("""<w:spacing w:after="60"/>""")
            }
            RichBlockType.NUMBERED -> {
                append("""<w:numPr><w:ilvl w:val="$indentLevel"/><w:numId w:val="2"/></w:numPr>""")
                append("""<w:spacing w:after="60"/>""")
            }
            RichBlockType.CHECKBOX -> {
                if (indentTwips > 0) append("""<w:ind w:left="$indentTwips"/>""")
                append("""<w:spacing w:after="60"/>""")
            }
            RichBlockType.PARAGRAPH -> {
                if (indentTwips > 0) append("""<w:ind w:left="$indentTwips"/>""")
                append("""<w:spacing w:after="100"/>""")
            }
            RichBlockType.DIVIDER -> Unit
        }
        append("</w:pPr>")

        if (block.type == RichBlockType.CHECKBOX) {
            val boxGlyph = if (block.checked) "☑  " else "☐  "
            append("<w:r><w:rPr>")
            append("""<w:color w:val="${if (block.checked) theme.accentHex else theme.inkMutedHex}"/>""")
            append("""<w:sz w:val="22"/>""")
            append("""</w:rPr><w:t xml:space="preserve">${xmlEscape(boxGlyph)}</w:t></w:r>""")
        }

        val isCallout = block.type == RichBlockType.CALLOUT
        val isHeading1 = block.type == RichBlockType.HEADING_1
        val isHeading2 = block.type == RichBlockType.HEADING_2
        val isChecked = block.type == RichBlockType.CHECKBOX && block.checked

        appendRichRuns(
            text = block.text,
            spans = block.spans,
            theme = theme,
            defaultFont = if (isCallout || isHeading1 || isHeading2) "Georgia" else "Plus Jakarta Sans",
            defaultSizeHalfPt = when {
                isHeading1 -> 36
                isHeading2 -> 28
                isCallout -> 23
                else -> 22
            },
            defaultBold = isHeading1 || isHeading2,
            defaultItalic = isCallout,
            defaultStrike = isChecked,
            defaultColorHex = if (isChecked) theme.inkMutedHex else theme.inkPrimaryHex
        )

        append("</w:p>")
    }

    private fun StringBuilder.appendRichRuns(
        text: String,
        spans: List<RichSpan>,
        theme: DocumentExportTheme,
        defaultFont: String,
        defaultSizeHalfPt: Int,
        defaultBold: Boolean,
        defaultItalic: Boolean,
        defaultStrike: Boolean,
        defaultColorHex: String
    ) {
        if (text.isEmpty()) {
            append("""<w:r><w:t></w:t></w:r>""")
            return
        }

        val safeSpans = spans.mapNotNull { it.clampedTo(text.length) }
        val boundaries = sortedSetOf(0, text.length)
        safeSpans.forEach {
            boundaries += it.start
            boundaries += it.end
        }
        val points = boundaries.toList()

        for (i in 0 until points.size - 1) {
            val s = points[i]
            val e = points[i + 1]
            if (s >= e) continue
            val segment = text.substring(s, e)

            var bold = defaultBold
            var italic = defaultItalic
            var underline = false
            var strike = defaultStrike
            var isVerse = false
            var highlightTone: HighlightTone? = null

            for (span in safeSpans) {
                if (span.start <= s && span.end >= e) {
                    when (span.kind) {
                        SpanStyleKind.BOLD -> bold = true
                        SpanStyleKind.ITALIC -> italic = true
                        SpanStyleKind.UNDERLINE -> underline = true
                        SpanStyleKind.STRIKETHROUGH -> strike = true
                        SpanStyleKind.VERSE_REF -> isVerse = true
                        SpanStyleKind.HIGHLIGHT -> highlightTone = span.highlight
                    }
                }
            }

            val runColor = when {
                defaultStrike -> theme.inkMutedHex
                isVerse -> theme.accentHex
                else -> defaultColorHex
            }

            append("<w:r><w:rPr>")
            append("""<w:rFonts w:ascii="$defaultFont" w:hAnsi="$defaultFont"/>""")
            if (bold) append("<w:b/>")
            if (italic) append("<w:i/>")
            if (underline || isVerse) append("""<w:u w:val="single"/>""")
            if (strike) append("<w:strike/>")
            append("""<w:color w:val="$runColor"/>""")
            append("""<w:sz w:val="$defaultSizeHalfPt"/><w:szCs w:val="$defaultSizeHalfPt"/>""")
            highlightTone?.let { tone ->
                append("""<w:shd w:val="clear" w:color="auto" w:fill="${theme.highlightHex(tone)}"/>""")
            }
            append("</w:rPr>")
            append("""<w:t xml:space="preserve">${xmlEscape(segment)}</w:t>""")
            append("</w:r>")
        }
    }

    private fun StringBuilder.appendImageParagraph(
        relId: String,
        imageId: Int,
        image: DocxEmbeddedImage
    ) {
        val ratio = image.heightPx.toDouble() / image.widthPx.toDouble()
        var widthEmu = MAX_IMAGE_WIDTH_EMU
        var heightEmu = (widthEmu * ratio).toLong()
        if (heightEmu > MAX_IMAGE_HEIGHT_EMU) {
            heightEmu = MAX_IMAGE_HEIGHT_EMU
            widthEmu = (heightEmu / ratio).toLong().coerceAtLeast(1L)
        }

        append("<w:p><w:pPr><w:jc w:val=\"center\"/><w:spacing w:before=\"80\" w:after=\"160\"/></w:pPr>")
        append("<w:r><w:drawing>")
        append("""<wp:inline distT="0" distB="0" distL="0" distR="0">""")
        append("""<wp:extent cx="$widthEmu" cy="$heightEmu"/>""")
        append("""<wp:docPr id="$imageId" name="Photo $imageId"/>""")
        append("""<wp:cNvGraphicFramePr><a:graphicFrameLocks noChangeAspect="1"/></wp:cNvGraphicFramePr>""")
        append("""<a:graphic><a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">""")
        append("""<pic:pic><pic:nvPicPr><pic:cNvPr id="$imageId" name="${xmlEscape(image.fileName)}"/><pic:cNvPicPr/></pic:nvPicPr>""")
        append("""<pic:blipFill><a:blip r:embed="$relId"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>""")
        append("""<pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="$widthEmu" cy="$heightEmu"/></a:xfrm>""")
        append("""<a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr></pic:pic>""")
        append("""</a:graphicData></a:graphic></wp:inline>""")
        append("</w:drawing></w:r></w:p>")
    }
}
