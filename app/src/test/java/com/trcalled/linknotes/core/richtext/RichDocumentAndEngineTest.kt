package com.trcalled.linknotes.core.richtext

import com.trcalled.linknotes.core.data.NoteMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RichDocumentAndEngineTest {

    @Test
    fun liveBlockTriggersConvertPrefixesCleanly() {
        val cases = listOf(
            "- Grace" to (RichBlockType.BULLET to "Grace"),
            "* Mercy" to (RichBlockType.BULLET to "Mercy"),
            "1. First point" to (RichBlockType.NUMBERED to "First point"),
            "[] Pray daily" to (RichBlockType.CHECKBOX to "Pray daily"),
            "[ ] Read Psalm 23" to (RichBlockType.CHECKBOX to "Read Psalm 23"),
            "[x] Fast morning" to (RichBlockType.CHECKBOX to "Fast morning"),
            "# Main Heading" to (RichBlockType.HEADING_1 to "Main Heading"),
            "## Subheading" to (RichBlockType.HEADING_2 to "Subheading"),
            ">> God is faithful" to (RichBlockType.CALLOUT to "God is faithful")
        )

        for ((input, expected) in cases) {
            val doc = RichDocument.empty()
            val blockId = doc.blocks.first().id
            val result = RichTextEditorEngine.applyBlockTextChange(
                document = doc,
                blockId = blockId,
                newTextRaw = input,
                newCursorRaw = input.length,
                typingStyle = TypingStyleState.DEFAULT,
                autoFormatLive = true,
                autoNormalizeRefs = true,
                autoCallouts = true
            )
            val block = result.document.blocks.first()
            assertEquals("Failed type for '$input'", expected.first, block.type)
            assertEquals("Failed text for '$input'", expected.second, block.text)
            if (input.startsWith("[x]")) {
                assertTrue(block.checked)
            }
        }
    }

    @Test
    fun dividerTriggerReplacesParagraphAndFocusesNewLine() {
        val doc = RichDocument.empty()
        val id = doc.blocks.first().id
        val result = RichTextEditorEngine.applyBlockTextChange(
            document = doc,
            blockId = id,
            newTextRaw = "---",
            newCursorRaw = 3,
            typingStyle = TypingStyleState.DEFAULT,
            autoFormatLive = true,
            autoNormalizeRefs = true,
            autoCallouts = true
        )
        assertEquals(2, result.document.blocks.size)
        assertEquals(RichBlockType.DIVIDER, result.document.blocks[0].type)
        assertEquals(RichBlockType.PARAGRAPH, result.document.blocks[1].type)
        assertEquals(result.document.blocks[1].id, result.focusedBlockId)
        assertEquals(0, result.cursorOffset)
    }

    @Test
    fun liveShorthandEnglishAndTagalogVerseFormattingWorks() {
        val doc = RichDocument.empty()
        val id = doc.blocks.first().id

        val engResult = RichTextEditorEngine.applyBlockTextChange(
            document = doc,
            blockId = id,
            newTextRaw = "Read jn 3 16 ",
            newCursorRaw = "Read jn 3 16 ".length,
            typingStyle = TypingStyleState.DEFAULT,
            autoFormatLive = true,
            autoNormalizeRefs = true,
            autoCallouts = true
        )
        val engBlock = engResult.document.blocks.first()
        assertEquals("Read John 3:16 ", engBlock.text)
        assertTrue(engBlock.spans.any { it.kind == SpanStyleKind.VERSE_REF && it.verseRef == "John 3:16" })

        val tlResult = RichTextEditorEngine.applyBlockTextChange(
            document = doc,
            blockId = id,
            newTextRaw = "Basahin awit 23 1 ",
            newCursorRaw = "Basahin awit 23 1 ".length,
            typingStyle = TypingStyleState.DEFAULT,
            autoFormatLive = true,
            autoNormalizeRefs = true,
            autoCallouts = true
        )
        val tlBlock = tlResult.document.blocks.first()
        assertEquals("Basahin Awit 23:1 ", tlBlock.text)
        assertTrue(tlBlock.spans.any { it.kind == SpanStyleKind.VERSE_REF && it.verseRef == "Awit 23:1" })
    }

    @Test
    fun smartEnterContinuesListAndExitsOnEmptyItem() {
        val start = RichDocument(
            blocks = listOf(RichBlock(id = "b1", type = RichBlockType.BULLET, text = "Love God"))
        )
        val continued = RichTextEditorEngine.applyBlockTextChange(
            document = start,
            blockId = "b1",
            newTextRaw = "Love God\n",
            newCursorRaw = 9,
            typingStyle = TypingStyleState.DEFAULT,
            autoFormatLive = true,
            autoNormalizeRefs = true,
            autoCallouts = true
        )
        assertEquals(2, continued.document.blocks.size)
        assertEquals(RichBlockType.BULLET, continued.document.blocks[0].type)
        assertEquals(RichBlockType.BULLET, continued.document.blocks[1].type)
        assertEquals("", continued.document.blocks[1].text)

        val emptyBulletId = continued.document.blocks[1].id
        val exited = RichTextEditorEngine.applyBlockTextChange(
            document = continued.document,
            blockId = emptyBulletId,
            newTextRaw = "\n",
            newCursorRaw = 1,
            typingStyle = TypingStyleState.DEFAULT,
            autoFormatLive = true,
            autoNormalizeRefs = true,
            autoCallouts = true
        )
        assertEquals(2, exited.document.blocks.size)
        assertEquals(RichBlockType.PARAGRAPH, exited.document.blocks[1].type)
    }

    @Test
    fun smartBackspaceOutdentsResetsTypeRemovesDividerAndMerges() {
        val doc = RichDocument(
            blocks = listOf(
                RichBlock(id = "p1", type = RichBlockType.PARAGRAPH, text = "Hello "),
                RichBlock(id = "d1", type = RichBlockType.DIVIDER),
                RichBlock(id = "b2", type = RichBlockType.BULLET, text = "world", indent = 1)
            )
        )

        // 1. Outdent
        val step1 = RichTextEditorEngine.handleBackspaceAtStart(doc, "b2")
        assertNotNull(step1)
        assertEquals(0, step1!!.document.blocks[2].indent)

        // 2. Convert bullet back to paragraph
        val step2 = RichTextEditorEngine.handleBackspaceAtStart(step1.document, "b2")
        assertNotNull(step2)
        assertEquals(RichBlockType.PARAGRAPH, step2!!.document.blocks[2].type)

        // 3. Remove preceding divider
        val step3 = RichTextEditorEngine.handleBackspaceAtStart(step2.document, "b2")
        assertNotNull(step3)
        assertEquals(2, step3!!.document.blocks.size)

        // 4. Merge into p1
        val step4 = RichTextEditorEngine.handleBackspaceAtStart(step3.document, "b2")
        assertNotNull(step4)
        assertEquals(1, step4!!.document.blocks.size)
        assertEquals("Hello world", step4.document.blocks[0].text)
        assertEquals(6, step4.cursorOffset)
    }

    @Test
    fun undoRedoHistoryRestoresMultipleStepsAccurately() {
        val snap0 = EditorSnapshot(
            document = RichDocument(blocks = listOf(RichBlock(id = "b1", text = "One"))),
            focusedBlockId = "b1",
            cursorOffset = 3
        )
        val snap1 = EditorSnapshot(
            document = RichDocument(blocks = listOf(RichBlock(id = "b1", text = "One Two"))),
            focusedBlockId = "b1",
            cursorOffset = 7
        )
        val snap2 = EditorSnapshot(
            document = RichDocument(blocks = listOf(RichBlock(id = "b1", text = "One Two Three"))),
            focusedBlockId = "b1",
            cursorOffset = 13
        )

        var history = RichHistory().push(snap0).push(snap1)
        assertTrue(history.canUndo)
        assertFalse(history.canRedo)

        val u1 = history.undo(snap2)!!
        history = u1.first
        assertEquals("One Two", u1.second.document.blocks.first().text)
        assertTrue(history.canRedo)

        val u2 = history.undo(u1.second)!!
        history = u2.first
        assertEquals("One", u2.second.document.blocks.first().text)
        assertFalse(history.canUndo)

        val r1 = history.redo(u2.second)!!
        assertEquals("One Two", r1.second.document.blocks.first().text)
    }

    @Test
    fun typingStyleAppliesToNewCharactersAndSelectionToggleClearsCleanly() {
        val doc = RichDocument(blocks = listOf(RichBlock(id = "b1", text = "Hi ")))
        val typed = RichTextEditorEngine.applyBlockTextChange(
            document = doc,
            blockId = "b1",
            newTextRaw = "Hi Grace",
            newCursorRaw = 8,
            typingStyle = TypingStyleState(bold = true, italic = true, highlight = HighlightTone.WARM_AMBER),
            autoFormatLive = false,
            autoNormalizeRefs = false,
            autoCallouts = false
        )
        val spans = typed.document.blocks.first().spans
        assertTrue(spans.any { it.kind == SpanStyleKind.BOLD && it.start == 3 && it.end == 8 })
        assertTrue(spans.any { it.kind == SpanStyleKind.ITALIC && it.start == 3 && it.end == 8 })
        assertTrue(spans.any { it.kind == SpanStyleKind.HIGHLIGHT && it.highlight == HighlightTone.WARM_AMBER })

        // Toggling bold off on the exact same range removes only bold
        val unbolded = RichTextEditorEngine.toggleInlineSpan(
            document = typed.document,
            blockId = "b1",
            selectionStart = 3,
            selectionEnd = 8,
            kind = SpanStyleKind.BOLD
        )
        assertFalse(unbolded.blocks.first().spans.any { it.kind == SpanStyleKind.BOLD })
        assertTrue(unbolded.blocks.first().spans.any { it.kind == SpanStyleKind.ITALIC })
    }

    @Test
    fun markdownAndLegacyPlainTextRoundTripPreservesStructure() {
        val legacy = """
            # Grace Changes Everything
            ## Main Points
            - First **bold** idea with *grace*
            1. Read John 3:16
            [x] Pray for friend
            >> He is faithful always
            ---
            Closing note
        """.trimIndent()

        val parsed = RichDocumentCodec.parseLegacyText(legacy)
        assertEquals(RichBlockType.HEADING_1, parsed.blocks[0].type)
        assertEquals(RichBlockType.HEADING_2, parsed.blocks[1].type)
        assertEquals(RichBlockType.BULLET, parsed.blocks[2].type)
        assertTrue(parsed.blocks[2].spans.any { it.kind == SpanStyleKind.BOLD })
        assertTrue(parsed.blocks[2].spans.any { it.kind == SpanStyleKind.ITALIC })
        assertEquals(RichBlockType.NUMBERED, parsed.blocks[3].type)
        assertTrue(parsed.blocks[3].spans.any { it.kind == SpanStyleKind.VERSE_REF })
        assertEquals(RichBlockType.CHECKBOX, parsed.blocks[4].type)
        assertTrue(parsed.blocks[4].checked)
        assertEquals(RichBlockType.CALLOUT, parsed.blocks[5].type)
        assertEquals(RichBlockType.DIVIDER, parsed.blocks[6].type)
        assertEquals(RichBlockType.PARAGRAPH, parsed.blocks[7].type)

        // Plain text sync preserves >> takeaway prefix for Remember & Reflect / Mentor Check-In
        val plain = RichDocumentCodec.toPlainText(parsed)
        assertTrue(plain.contains(">> He is faithful always"))
        assertTrue(plain.contains("☑ Pray for friend"))
        assertTrue(plain.contains("• First bold idea with grace"))

        // Markdown round-trip preserves inline tokens
        val md = RichDocumentCodec.toMarkdown(parsed)
        assertTrue(md.contains("# Grace Changes Everything"))
        assertTrue(md.contains("**bold**"))
        assertTrue(md.contains("*grace*"))
        assertTrue(md.contains("[x] Pray for friend"))

        // JSON serializer round-trip preserves everything losslessly
        val encoded = RichDocumentSerializer.encode(parsed)
        val decoded = RichDocumentSerializer.decodeOrParseLegacy(encoded, "")
        assertEquals(parsed.blocks.size, decoded.blocks.size)
        assertEquals(parsed.blocks[2].spans.size, decoded.blocks[2].spans.size)
    }

    @Test
    fun templatesExistForAllFiveModes() {
        NoteMode.entries.forEach { mode ->
            val template = RichTextEditorEngine.templateForMode(mode)
            assertTrue("Template for $mode should have blocks", template.blocks.size >= 2)
        }
    }
}
