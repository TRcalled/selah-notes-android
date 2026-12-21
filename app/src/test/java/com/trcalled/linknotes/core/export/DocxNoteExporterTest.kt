package com.trcalled.linknotes.core.export

import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.richtext.HighlightTone
import com.trcalled.linknotes.core.richtext.RichBlock
import com.trcalled.linknotes.core.richtext.RichBlockType
import com.trcalled.linknotes.core.richtext.RichDocument
import com.trcalled.linknotes.core.richtext.RichSpan
import com.trcalled.linknotes.core.richtext.SpanStyleKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.xml.sax.InputSource
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.StringReader
import java.nio.charset.StandardCharsets
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

class DocxNoteExporterTest {

    @Test
    fun xmlEscapeEscapesSpecialCharactersAndStripsInvalidControlChars() {
        val raw = "Grace & Peace <John 3:16> \"Love\" 'Always'\u0000\u000B!"
        val escaped = DocxNoteExporter.xmlEscape(raw)
        assertEquals(
            "Grace &amp; Peace &lt;John 3:16&gt; &quot;Love&quot; &apos;Always&apos;!",
            escaped
        )
    }

    @Test
    fun generatesValidOoxmlArchiveWithAllRequiredPartsAndWellFormedXml() {
        val doc = RichDocument(
            blocks = listOf(
                RichBlock(type = RichBlockType.HEADING_1, text = "Faith & Hope <Today>"),
                RichBlock(
                    type = RichBlockType.PARAGRAPH,
                    text = "Read John 3:16 & trust Him.",
                    spans = listOf(
                        RichSpan(0, 4, SpanStyleKind.BOLD),
                        RichSpan(5, 14, SpanStyleKind.VERSE_REF, verseRef = "John 3:16"),
                        RichSpan(17, 22, SpanStyleKind.HIGHLIGHT, highlight = HighlightTone.WARM_AMBER)
                    )
                ),
                RichBlock(type = RichBlockType.BULLET, text = "Bullet <A>", indent = 0),
                RichBlock(type = RichBlockType.NUMBERED, text = "Point & B", indent = 0),
                RichBlock(type = RichBlockType.CHECKBOX, text = "Pray \"always\"", checked = true),
                RichBlock(type = RichBlockType.CALLOUT, text = "God's mercies > our fears"),
                RichBlock(type = RichBlockType.DIVIDER)
            )
        )

        val payload = ExportNotePayload(
            mode = NoteMode.SERMON,
            title = "Grace & Truth <Series>",
            speaker = "Ptr. Mark & Team",
            series = "John's Gospel",
            churchOrEvent = "Home Church",
            passage = "John 3:16",
            keyVerse = "John 3:16",
            tags = listOf("Grace", "Faith&Hope"),
            sections = mapOf("Next Step" to "Share <peace> & pray"),
            document = doc,
            imageFiles = emptyList(),
            updatedAtEpochMs = 1_700_000_000_000L,
            dateLabel = "Dec 21, 2026"
        )

        val fakeImage = DocxEmbeddedImage(
            fileName = "image1.jpg",
            contentType = "image/jpeg",
            extension = "jpg",
            bytes = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte()),
            widthPx = 800,
            heightPx = 600
        )

        val out = ByteArrayOutputStream()
        DocxNoteExporter.writeDocxArchive(
            payload = payload,
            theme = DocumentExportTheme.WARM_PARCHMENT,
            images = listOf(fakeImage),
            outputStream = out
        )

        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                entries[entry.name] = zip.readBytes()
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        // Verify all required OOXML entries are present
        val required = listOf(
            "[Content_Types].xml",
            "_rels/.rels",
            "word/_rels/document.xml.rels",
            "word/settings.xml",
            "word/styles.xml",
            "word/numbering.xml",
            "word/document.xml",
            "word/media/image1.jpg"
        )
        required.forEach { name ->
            assertTrue("Missing archive entry: $name", entries.containsKey(name))
        }

        // Parse every XML entry to prove 100% well-formed XML (valid escaping!)
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val builder = factory.newDocumentBuilder()
        entries.filterKeys { it.endsWith(".xml") || it.endsWith(".rels") }.forEach { (name, bytes) ->
            val xmlString = String(bytes, StandardCharsets.UTF_8)
            val parsed = builder.parse(InputSource(StringReader(xmlString)))
            assertNotNull("Failed to parse XML entry $name", parsed.documentElement)
        }

        // Confirm escaped entities and embedded image reference exist inside word/document.xml
        val docXml = String(entries["word/document.xml"]!!, StandardCharsets.UTF_8)
        assertTrue(docXml.contains("Grace &amp; Truth &lt;Series&gt;"))
        assertTrue(docXml.contains("God&apos;s mercies &gt; our fears"))
        assertTrue(docXml.contains("r:embed=\"rIdImg1\""))
        assertTrue(docXml.contains("<w:b/>"))
        assertTrue(docXml.contains("<w:strike/>"))
        assertTrue(docXml.contains("w:fill=\"F9EBB8\""))
        assertFalse(docXml.contains("<Series>"))
    }
}
