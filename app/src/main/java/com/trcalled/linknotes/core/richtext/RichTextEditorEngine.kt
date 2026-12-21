package com.trcalled.linknotes.core.richtext

import androidx.compose.runtime.Immutable
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.NoteMode

@Immutable
data class TypingStyleState(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val highlight: HighlightTone? = null
) {
    fun hasAnyActive(): Boolean = bold || italic || underline || strikethrough || highlight != null

    fun toggle(kind: SpanStyleKind, tone: HighlightTone? = null): TypingStyleState = when (kind) {
        SpanStyleKind.BOLD -> copy(bold = !bold)
        SpanStyleKind.ITALIC -> copy(italic = !italic)
        SpanStyleKind.UNDERLINE -> copy(underline = !underline)
        SpanStyleKind.STRIKETHROUGH -> copy(strikethrough = !strikethrough)
        SpanStyleKind.HIGHLIGHT -> copy(highlight = if (highlight == tone) null else tone)
        SpanStyleKind.VERSE_REF -> this
    }

    fun isActive(kind: SpanStyleKind): Boolean = when (kind) {
        SpanStyleKind.BOLD -> bold
        SpanStyleKind.ITALIC -> italic
        SpanStyleKind.UNDERLINE -> underline
        SpanStyleKind.STRIKETHROUGH -> strikethrough
        SpanStyleKind.HIGHLIGHT -> highlight != null
        SpanStyleKind.VERSE_REF -> false
    }

    companion object {
        val DEFAULT = TypingStyleState()
    }
}

@Immutable
data class EditorSnapshot(
    val document: RichDocument,
    val focusedBlockId: String,
    val cursorOffset: Int
)

@Immutable
data class RichHistory(
    val past: List<EditorSnapshot> = emptyList(),
    val future: List<EditorSnapshot> = emptyList(),
    val maxSteps: Int = 50
) {
    val canUndo: Boolean get() = past.isNotEmpty()
    val canRedo: Boolean get() = future.isNotEmpty()

    fun push(snapshot: EditorSnapshot): RichHistory {
        val last = past.lastOrNull()
        if (last == snapshot) return this
        val nextPast = (past + snapshot).takeLast(maxSteps)
        return copy(past = nextPast, future = emptyList())
    }

    fun undo(current: EditorSnapshot): Pair<RichHistory, EditorSnapshot>? {
        if (past.isEmpty()) return null
        val previous = past.last()
        return copy(
            past = past.dropLast(1),
            future = listOf(current) + future.take(maxSteps - 1)
        ) to previous
    }

    fun redo(current: EditorSnapshot): Pair<RichHistory, EditorSnapshot>? {
        if (future.isEmpty()) return null
        val next = future.first()
        return copy(
            past = (past + current).takeLast(maxSteps),
            future = future.drop(1)
        ) to next
    }
}

data class BlockEditResult(
    val document: RichDocument,
    val focusedBlockId: String,
    val cursorOffset: Int,
    val pushToUndo: Boolean = false
)

data class TidyStats(
    val refsFormatted: Int = 0,
    val linesTidied: Int = 0
) {
    val changed: Boolean get() = refsFormatted > 0 || linesTidied > 0

    fun summaryMessage(): String {
        if (!changed) return "Already looking neat and tidy"
        val parts = buildList {
            if (refsFormatted > 0) add("$refsFormatted ${if (refsFormatted == 1) "verse" else "verses"}")
            if (linesTidied > 0) add("$linesTidied ${if (linesTidied == 1) "line" else "lines"}")
        }
        return "Tidied ${parts.joinToString(" · ")}"
    }
}

/**
 * Pure, immutable, 100% unit-testable WYSIWYG block & inline-span editing engine.
 * Operates strictly on 1:1 block text character ranges so Compose uses OffsetMapping.Identity
 * with zero risk of index crashes.
 */
object RichTextEditorEngine {

    private val triggerBullet = Regex("^[-*]\\s(.*)$")
    private val triggerNumbered = Regex("^1[.)]\\s(.*)$")
    private val triggerCheckboxEmpty = Regex("^\\[\\s?]\\s(.*)$")
    private val triggerCheckboxDone = Regex("^\\[[xX]]\\s(.*)$")
    private val triggerHeading2 = Regex("^##\\s(.*)$")
    private val triggerHeading1 = Regex("^#\\s(.*)$")
    private val triggerCallout = Regex("^>>\\s(.*)$")
    private val trailingDelimiterRegex = Regex("[\\s,.;:!?)]$")

    /**
     * Handles a text change inside a single block, shifting spans cleanly,
     * applying active typing toggles to newly inserted characters, and triggering
     * live block/verse auto-formatting when enabled.
     */
    fun applyBlockTextChange(
        document: RichDocument,
        blockId: String,
        newTextRaw: String,
        newCursorRaw: Int,
        typingStyle: TypingStyleState,
        autoFormatLive: Boolean,
        autoNormalizeRefs: Boolean,
        autoCallouts: Boolean
    ): BlockEditResult {
        val index = document.blocks.indexOfFirst { it.id == blockId }
        if (index < 0) {
            val safeDoc = document.normalized()
            return BlockEditResult(safeDoc, safeDoc.blocks.first().id, 0)
        }
        val oldBlock = document.blocks[index]

        // Multi-line input (Enter or multi-line paste)
        if (newTextRaw.contains('\n')) {
            return handleMultilineChange(
                document = document,
                blockIndex = index,
                newTextRaw = newTextRaw.replace("\r\n", "\n"),
                newCursorRaw = newCursorRaw,
                typingStyle = typingStyle,
                autoNormalizeRefs = autoFormatLive && autoNormalizeRefs
            )
        }

        val oldText = oldBlock.text
        val diff = computeTextDiff(oldText, newTextRaw)
        var shiftedSpans = shiftSpans(oldBlock.spans, diff)

        // Apply active typing toggles to newly typed characters
        if (diff.insertedLength > 0 && typingStyle.hasAnyActive()) {
            val insertStart = diff.start
            val insertEnd = diff.start + diff.insertedLength
            shiftedSpans = applyTypingStyle(shiftedSpans, insertStart, insertEnd, typingStyle)
        }

        var updatedBlock = oldBlock.copy(text = newTextRaw, spans = shiftedSpans).sanitized()
        var updatedCursor = newCursorRaw.coerceIn(0, updatedBlock.text.length)
        var pushUndo = false

        if (autoFormatLive) {
            // Live divider trigger: exact "---" on a paragraph
            if (updatedBlock.type == RichBlockType.PARAGRAPH && updatedBlock.text == "---") {
                val divider = RichBlock(id = updatedBlock.id, type = RichBlockType.DIVIDER)
                val nextParagraph = RichBlock(type = RichBlockType.PARAGRAPH)
                val nextBlocks = document.blocks.toMutableList().apply {
                    set(index, divider)
                    add(index + 1, nextParagraph)
                }
                return BlockEditResult(
                    document = RichDocument(blocks = nextBlocks).normalized(),
                    focusedBlockId = nextParagraph.id,
                    cursorOffset = 0,
                    pushToUndo = true
                )
            }

            // Live block-prefix triggers (only on paragraphs so user can type # or - inside headings/lists)
            if (updatedBlock.type == RichBlockType.PARAGRAPH) {
                val converted = matchBlockTrigger(updatedBlock, updatedCursor, autoCallouts)
                if (converted != null) {
                    updatedBlock = converted.first
                    updatedCursor = converted.second
                    pushUndo = true
                }
            }

            // Live shorthand English/Tagalog verse normalization once a trailing delimiter is typed
            if (autoNormalizeRefs && diff.insertedLength > 0) {
                val typedTail = if (updatedCursor > 0 && updatedCursor <= updatedBlock.text.length) {
                    updatedBlock.text.substring(updatedCursor - 1, updatedCursor)
                } else ""
                if (trailingDelimiterRegex.matches(typedTail)) {
                    val (normBlock, normCursor, changedCount) = normalizeVerseRefsInBlock(
                        block = updatedBlock,
                        cursorOffset = updatedCursor
                    )
                    if (changedCount > 0) {
                        updatedBlock = normBlock
                        updatedCursor = normCursor
                        pushUndo = true
                    }
                }
            }
        }

        // Keep live VERSE_REF spans synchronized
        updatedBlock = updatedBlock.copy(
            spans = RichDocumentCodec.appendVerseSpans(updatedBlock.text, updatedBlock.spans)
        ).sanitized()

        val nextBlocks = document.blocks.toMutableList().apply { set(index, updatedBlock) }
        return BlockEditResult(
            document = RichDocument(blocks = nextBlocks).normalized(),
            focusedBlockId = updatedBlock.id,
            cursorOffset = updatedCursor.coerceIn(0, updatedBlock.text.length),
            pushToUndo = pushUndo
        )
    }

    private fun matchBlockTrigger(
        block: RichBlock,
        cursor: Int,
        autoCallouts: Boolean
    ): Pair<RichBlock, Int>? {
        val text = block.text

        fun convert(targetType: RichBlockType, prefixLen: Int, checked: Boolean = false): Pair<RichBlock, Int> {
            val newText = text.substring(prefixLen)
            val diff = TextDiff(start = 0, oldEnd = prefixLen, insertedLength = 0)
            val shifted = shiftSpans(block.spans, diff)
            val newBlock = block.copy(
                type = targetType,
                text = newText,
                spans = shifted,
                checked = checked
            ).sanitized()
            return newBlock to (cursor - prefixLen).coerceIn(0, newText.length)
        }

        if (triggerHeading2.matches(text)) return convert(RichBlockType.HEADING_2, 3)
        if (triggerHeading1.matches(text)) return convert(RichBlockType.HEADING_1, 2)
        if (autoCallouts && triggerCallout.matches(text)) return convert(RichBlockType.CALLOUT, 3)
        if (triggerCheckboxDone.matches(text)) {
            val prefixLen = text.indexOf(']') + 2
            return convert(RichBlockType.CHECKBOX, prefixLen, checked = true)
        }
        if (triggerCheckboxEmpty.matches(text)) {
            val prefixLen = text.indexOf(']') + 2
            return convert(RichBlockType.CHECKBOX, prefixLen, checked = false)
        }
        if (triggerNumbered.matches(text)) return convert(RichBlockType.NUMBERED, 3)
        if (triggerBullet.matches(text)) return convert(RichBlockType.BULLET, 2)

        return null
    }

    private fun handleMultilineChange(
        document: RichDocument,
        blockIndex: Int,
        newTextRaw: String,
        newCursorRaw: Int,
        typingStyle: TypingStyleState,
        autoNormalizeRefs: Boolean
    ): BlockEditResult {
        val oldBlock = document.blocks[blockIndex]
        val lines = newTextRaw.split("\n")

        // Single Enter key press inside an existing block
        if (lines.size == 2 && newTextRaw.length == oldBlock.text.length + 1) {
            val newlineIdx = newTextRaw.indexOf('\n')
            val beforeText = oldBlock.text.substring(0, newlineIdx.coerceIn(0, oldBlock.text.length))
            val afterText = oldBlock.text.substring(newlineIdx.coerceIn(0, oldBlock.text.length))

            // Enter on an empty list/callout/heading item exits cleanly to Paragraph (or outdents first)
            val isListOrSpecial = oldBlock.type != RichBlockType.PARAGRAPH && oldBlock.type != RichBlockType.DIVIDER
            if (isListOrSpecial && oldBlock.text.isBlank()) {
                val exited = if (oldBlock.indent > 0 && oldBlock.type in listOf(
                        RichBlockType.BULLET, RichBlockType.NUMBERED, RichBlockType.CHECKBOX
                    )
                ) {
                    oldBlock.copy(indent = oldBlock.indent - 1)
                } else {
                    oldBlock.copy(type = RichBlockType.PARAGRAPH, checked = false, indent = 0)
                }
                val nextBlocks = document.blocks.toMutableList().apply { set(blockIndex, exited) }
                return BlockEditResult(
                    document = RichDocument(blocks = nextBlocks).normalized(),
                    focusedBlockId = exited.id,
                    cursorOffset = 0,
                    pushToUndo = true
                )
            }

            // Split spans cleanly at newlineIdx
            val (beforeSpans, afterSpans) = splitSpans(oldBlock.spans, newlineIdx)
            var currentBlock = oldBlock.copy(text = beforeText, spans = beforeSpans).sanitized()
            if (autoNormalizeRefs) {
                currentBlock = normalizeVerseRefsInBlock(currentBlock, currentBlock.text.length).first
            }
            currentBlock = currentBlock.copy(
                spans = RichDocumentCodec.appendVerseSpans(currentBlock.text, currentBlock.spans)
            ).sanitized()

            val nextType = when (oldBlock.type) {
                RichBlockType.BULLET -> RichBlockType.BULLET
                RichBlockType.NUMBERED -> RichBlockType.NUMBERED
                RichBlockType.CHECKBOX -> RichBlockType.CHECKBOX
                RichBlockType.HEADING_1,
                RichBlockType.HEADING_2,
                RichBlockType.CALLOUT,
                RichBlockType.PARAGRAPH,
                RichBlockType.DIVIDER -> RichBlockType.PARAGRAPH
            }
            val nextIndent = if (nextType == RichBlockType.PARAGRAPH) 0 else oldBlock.indent
            val newBlock = RichBlock(
                type = nextType,
                text = afterText,
                spans = RichDocumentCodec.appendVerseSpans(afterText, afterSpans),
                checked = false,
                indent = nextIndent
            ).sanitized()

            val nextBlocks = document.blocks.toMutableList().apply {
                set(blockIndex, currentBlock)
                add(blockIndex + 1, newBlock)
            }
            return BlockEditResult(
                document = RichDocument(blocks = nextBlocks).normalized(),
                focusedBlockId = newBlock.id,
                cursorOffset = 0,
                pushToUndo = true
            )
        }

        // Multi-line paste: replace current block with parsed lines
        val parsedBlocks = lines.mapIndexed { i, line ->
            val baseBlock = RichDocumentCodec.parseLegacyText(line).blocks.first()
            if (i == 0 && oldBlock.type != RichBlockType.PARAGRAPH && baseBlock.type == RichBlockType.PARAGRAPH) {
                baseBlock.copy(
                    id = oldBlock.id,
                    type = oldBlock.type,
                    indent = oldBlock.indent,
                    checked = oldBlock.checked
                )
            } else if (i == 0) {
                baseBlock.copy(id = oldBlock.id)
            } else {
                baseBlock
            }
        }
        val nextBlocks = document.blocks.toMutableList().apply {
            removeAt(blockIndex)
            addAll(blockIndex, parsedBlocks)
        }
        val focusBlock = parsedBlocks.last()
        return BlockEditResult(
            document = RichDocument(blocks = nextBlocks).normalized(),
            focusedBlockId = focusBlock.id,
            cursorOffset = focusBlock.text.length,
            pushToUndo = true
        )
    }

    /**
     * Handles smart Backspace at offset 0 of a block:
     * 1) Outdent if indented
     * 2) Convert non-paragraph block back to Paragraph
     * 3) Remove preceding Divider, or merge with previous text block
     */
    fun handleBackspaceAtStart(
        document: RichDocument,
        blockId: String
    ): BlockEditResult? {
        val index = document.blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return null
        val current = document.blocks[index]

        if (current.indent > 0) {
            val updated = current.copy(indent = current.indent - 1)
            val nextBlocks = document.blocks.toMutableList().apply { set(index, updated) }
            return BlockEditResult(
                document = RichDocument(blocks = nextBlocks).normalized(),
                focusedBlockId = updated.id,
                cursorOffset = 0,
                pushToUndo = true
            )
        }

        if (current.type != RichBlockType.PARAGRAPH) {
            val updated = current.copy(type = RichBlockType.PARAGRAPH, checked = false)
            val nextBlocks = document.blocks.toMutableList().apply { set(index, updated) }
            return BlockEditResult(
                document = RichDocument(blocks = nextBlocks).normalized(),
                focusedBlockId = updated.id,
                cursorOffset = 0,
                pushToUndo = true
            )
        }

        if (index == 0) return null

        val prev = document.blocks[index - 1]
        if (prev.type == RichBlockType.DIVIDER) {
            val nextBlocks = document.blocks.toMutableList().apply { removeAt(index - 1) }
            return BlockEditResult(
                document = RichDocument(blocks = nextBlocks).normalized(),
                focusedBlockId = current.id,
                cursorOffset = 0,
                pushToUndo = true
            )
        }

        val mergeOffset = prev.text.length
        val shiftedCurrentSpans = current.spans.mapNotNull {
            it.copy(start = it.start + mergeOffset, end = it.end + mergeOffset)
                .clampedTo(mergeOffset + current.text.length)
        }
        val mergedText = prev.text + current.text
        val mergedBlock = prev.copy(
            text = mergedText,
            spans = RichDocumentCodec.appendVerseSpans(
                mergedText,
                (prev.spans.filterNot { it.kind == SpanStyleKind.VERSE_REF } +
                    shiftedCurrentSpans.filterNot { it.kind == SpanStyleKind.VERSE_REF })
            )
        ).sanitized()

        val nextBlocks = document.blocks.toMutableList().apply {
            set(index - 1, mergedBlock)
            removeAt(index)
        }
        return BlockEditResult(
            document = RichDocument(blocks = nextBlocks).normalized(),
            focusedBlockId = mergedBlock.id,
            cursorOffset = mergeOffset,
            pushToUndo = true
        )
    }

    /**
     * Toggles an inline span style across [selectionStart, selectionEnd).
     * If the entire range is already covered by that style (and tone for highlights), removes it.
     */
    fun toggleInlineSpan(
        document: RichDocument,
        blockId: String,
        selectionStart: Int,
        selectionEnd: Int,
        kind: SpanStyleKind,
        highlightTone: HighlightTone? = null
    ): RichDocument {
        val index = document.blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return document
        val block = document.blocks[index]
        val start = minOf(selectionStart, selectionEnd).coerceIn(0, block.text.length)
        val end = maxOf(selectionStart, selectionEnd).coerceIn(0, block.text.length)
        if (start >= end) return document

        val updatedSpans = toggleSpanInList(block.spans, start, end, kind, highlightTone)
        val updatedBlock = block.copy(spans = updatedSpans).sanitized()
        val nextBlocks = document.blocks.toMutableList().apply { set(index, updatedBlock) }
        return RichDocument(blocks = nextBlocks).normalized()
    }

    fun toggleBlockType(
        document: RichDocument,
        blockId: String,
        targetType: RichBlockType
    ): RichDocument {
        val index = document.blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return document
        val current = document.blocks[index]
        if (current.type == RichBlockType.DIVIDER) return document

        val nextType = if (current.type == targetType) RichBlockType.PARAGRAPH else targetType
        val updated = current.copy(
            type = nextType,
            checked = if (nextType == RichBlockType.CHECKBOX) current.checked else false,
            indent = if (nextType == RichBlockType.HEADING_1 || nextType == RichBlockType.HEADING_2) 0 else current.indent
        )
        val nextBlocks = document.blocks.toMutableList().apply { set(index, updated) }
        return RichDocument(blocks = nextBlocks).normalized()
    }

    fun toggleCheckbox(document: RichDocument, blockId: String): RichDocument {
        val index = document.blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return document
        val current = document.blocks[index]
        if (current.type != RichBlockType.CHECKBOX) return document
        val nextBlocks = document.blocks.toMutableList().apply {
            set(index, current.copy(checked = !current.checked))
        }
        return RichDocument(blocks = nextBlocks).normalized()
    }

    fun adjustIndent(document: RichDocument, blockId: String, delta: Int): RichDocument {
        val index = document.blocks.indexOfFirst { it.id == blockId }
        if (index < 0) return document
        val current = document.blocks[index]
        if (current.type == RichBlockType.DIVIDER ||
            current.type == RichBlockType.HEADING_1 ||
            current.type == RichBlockType.HEADING_2
        ) {
            return document
        }
        val nextIndent = (current.indent + delta).coerceIn(0, RichBlock.MAX_INDENT)
        if (nextIndent == current.indent) return document
        val nextBlocks = document.blocks.toMutableList().apply {
            set(index, current.copy(indent = nextIndent))
        }
        return RichDocument(blocks = nextBlocks).normalized()
    }

    fun insertDividerAfter(document: RichDocument, blockId: String): BlockEditResult {
        val index = document.blocks.indexOfFirst { it.id == blockId }
            .let { if (it < 0) document.blocks.lastIndex else it }
        val divider = RichBlock(type = RichBlockType.DIVIDER)
        val trailing = RichBlock(type = RichBlockType.PARAGRAPH)
        val nextBlocks = document.blocks.toMutableList().apply {
            add(index + 1, divider)
            add(index + 2, trailing)
        }
        return BlockEditResult(
            document = RichDocument(blocks = nextBlocks).normalized(),
            focusedBlockId = trailing.id,
            cursorOffset = 0,
            pushToUndo = true
        )
    }

    fun removeBlock(document: RichDocument, blockId: String): BlockEditResult {
        if (document.blocks.size <= 1) {
            val fresh = RichDocument.empty()
            return BlockEditResult(fresh, fresh.blocks.first().id, 0, pushToUndo = true)
        }
        val index = document.blocks.indexOfFirst { it.id == blockId }
        if (index < 0) {
            return BlockEditResult(document, document.blocks.last().id, document.blocks.last().text.length)
        }
        val nextBlocks = document.blocks.toMutableList().apply { removeAt(index) }
        val focusIdx = (index - 1).coerceIn(0, nextBlocks.lastIndex)
        val focusBlock = nextBlocks[focusIdx]
        return BlockEditResult(
            document = RichDocument(blocks = nextBlocks).normalized(),
            focusedBlockId = focusBlock.id,
            cursorOffset = focusBlock.text.length,
            pushToUndo = true
        )
    }

    fun insertTextAtCursor(
        document: RichDocument,
        blockId: String,
        cursorStart: Int,
        cursorEnd: Int,
        snippet: String,
        typingStyle: TypingStyleState = TypingStyleState.DEFAULT
    ): BlockEditResult {
        val index = document.blocks.indexOfFirst { it.id == blockId }
            .let { if (it < 0) document.blocks.lastIndex else it }
        val block = document.blocks[index]
        val safeStart = minOf(cursorStart, cursorEnd).coerceIn(0, block.text.length)
        val safeEnd = maxOf(cursorStart, cursorEnd).coerceIn(0, block.text.length)
        val newText = block.text.substring(0, safeStart) + snippet + block.text.substring(safeEnd)
        val newCursor = safeStart + snippet.length
        return applyBlockTextChange(
            document = document,
            blockId = block.id,
            newTextRaw = newText,
            newCursorRaw = newCursor,
            typingStyle = typingStyle,
            autoFormatLive = false,
            autoNormalizeRefs = false,
            autoCallouts = false
        ).copy(pushToUndo = true)
    }

    /**
     * Runs 100% offline cleanup across all blocks: normalizes shorthand verse refs,
     * trims trailing whitespace, collapses consecutive empty paragraphs, and keeps
     * all inline styles intact.
     */
    fun tidyDocument(
        document: RichDocument,
        normalizeRefs: Boolean = true
    ): Pair<RichDocument, TidyStats> {
        var refsFormatted = 0
        var linesTidied = 0
        val out = mutableListOf<RichBlock>()
        var consecutiveEmpty = 0

        for (rawBlock in document.blocks) {
            if (rawBlock.type == RichBlockType.DIVIDER) {
                consecutiveEmpty = 0
                out += rawBlock
                continue
            }

            val isBlankParagraph = rawBlock.type == RichBlockType.PARAGRAPH && rawBlock.text.isBlank()
            if (isBlankParagraph) {
                consecutiveEmpty++
                if (consecutiveEmpty > 1) {
                    linesTidied++
                    continue
                }
                if (rawBlock.text.isNotEmpty()) {
                    linesTidied++
                    out += rawBlock.copy(text = "", spans = emptyList())
                } else {
                    out += rawBlock
                }
                continue
            }
            consecutiveEmpty = 0

            var current = rawBlock
            val trimmedRight = current.text.trimEnd(' ', '\t')
            if (trimmedRight.length != current.text.length) {
                current = current.copy(
                    text = trimmedRight,
                    spans = current.spans.mapNotNull { it.clampedTo(trimmedRight.length) }
                )
                linesTidied++
            }

            if (normalizeRefs) {
                val (normBlock, _, count) = normalizeVerseRefsInBlock(current, current.text.length)
                if (count > 0) {
                    current = normBlock
                    refsFormatted += count
                }
            }

            current = current.copy(
                spans = RichDocumentCodec.appendVerseSpans(current.text, current.spans)
            ).sanitized()
            out += current
        }

        return RichDocument(blocks = out).normalized() to TidyStats(
            refsFormatted = refsFormatted,
            linesTidied = linesTidied
        )
    }

    /**
     * Computes display labels for NUMBERED blocks (e.g. "1.", "2." at indent 0;
     * "a.", "b." at indent 1; "i.", "ii." at indent 2+).
     */
    fun computeNumberedLabels(blocks: List<RichBlock>): Map<String, String> {
        val labels = mutableMapOf<String, String>()
        val counters = IntArray(RichBlock.MAX_INDENT + 1)

        for (block in blocks) {
            if (block.type == RichBlockType.NUMBERED) {
                val lvl = block.indent.coerceIn(0, RichBlock.MAX_INDENT)
                for (i in (lvl + 1) until counters.size) counters[i] = 0
                counters[lvl] += 1
                val count = counters[lvl]
                labels[block.id] = when (lvl) {
                    0 -> "$count."
                    1 -> "${('a' + ((count - 1) % 26))}."
                    else -> "${toLowerRoman(count)}."
                }
            } else {
                counters.fill(0)
            }
        }
        return labels
    }

    /**
     * Detects unique normalized Scripture references across header fields and rich blocks.
     */
    fun detectUniqueVerses(
        passage: String,
        keyVerse: String,
        document: RichDocument
    ): List<DetectedVerse> {
        val combined = buildString {
            if (keyVerse.isNotBlank()) appendLine(keyVerse)
            if (passage.isNotBlank()) appendLine(passage)
            document.blocks.forEach { block ->
                if (block.text.isNotBlank()) appendLine(block.text)
            }
        }
        return VerseDetector.detectUniqueNormalized(combined)
    }

    /**
     * Extracts quiet takeaway callout text from CALLOUT blocks.
     */
    fun extractTakeaways(document: RichDocument): List<String> =
        document.blocks
            .filter { it.type == RichBlockType.CALLOUT && it.text.isNotBlank() }
            .map { it.text.trim() }

    /**
     * Returns starter blocks for a beginner-friendly 1-tap mode template prompt.
     */
    fun templateForMode(mode: NoteMode): RichDocument {
        val blocks = when (mode) {
            NoteMode.DEVOTION -> listOf(
                RichBlock(type = RichBlockType.HEADING_2, text = "Scripture"),
                RichBlock(type = RichBlockType.PARAGRAPH, text = ""),
                RichBlock(type = RichBlockType.HEADING_2, text = "Observation"),
                RichBlock(type = RichBlockType.PARAGRAPH, text = ""),
                RichBlock(type = RichBlockType.HEADING_2, text = "Application"),
                RichBlock(type = RichBlockType.CHECKBOX, text = ""),
                RichBlock(type = RichBlockType.HEADING_2, text = "Prayer"),
                RichBlock(type = RichBlockType.CALLOUT, text = "")
            )
            NoteMode.SERMON -> listOf(
                RichBlock(type = RichBlockType.HEADING_2, text = "Main Points"),
                RichBlock(type = RichBlockType.NUMBERED, text = ""),
                RichBlock(type = RichBlockType.HEADING_2, text = "Key Takeaway"),
                RichBlock(type = RichBlockType.CALLOUT, text = ""),
                RichBlock(type = RichBlockType.HEADING_2, text = "Next Step"),
                RichBlock(type = RichBlockType.CHECKBOX, text = "")
            )
            NoteMode.CONFERENCE -> listOf(
                RichBlock(type = RichBlockType.HEADING_2, text = "Highlights"),
                RichBlock(type = RichBlockType.BULLET, text = ""),
                RichBlock(type = RichBlockType.HEADING_2, text = "Action Items"),
                RichBlock(type = RichBlockType.CHECKBOX, text = "")
            )
            NoteMode.BIBLE_STUDY -> listOf(
                RichBlock(type = RichBlockType.HEADING_2, text = "Context"),
                RichBlock(type = RichBlockType.PARAGRAPH, text = ""),
                RichBlock(type = RichBlockType.HEADING_2, text = "Questions"),
                RichBlock(type = RichBlockType.BULLET, text = ""),
                RichBlock(type = RichBlockType.HEADING_2, text = "Group Insights"),
                RichBlock(type = RichBlockType.CALLOUT, text = "")
            )
            NoteMode.OUTLINE -> listOf(
                RichBlock(type = RichBlockType.HEADING_1, text = "Message Title"),
                RichBlock(type = RichBlockType.NUMBERED, text = "", indent = 0),
                RichBlock(type = RichBlockType.NUMBERED, text = "", indent = 1),
                RichBlock(type = RichBlockType.DIVIDER),
                RichBlock(type = RichBlockType.HEADING_2, text = "Closing Appeal"),
                RichBlock(type = RichBlockType.CALLOUT, text = "")
            )
        }
        return RichDocument(blocks = blocks).normalized()
    }

    /**
     * Checks which inline styles are currently active at a selection or collapsed caret.
     */
    fun activeStylesAt(
        block: RichBlock,
        selStart: Int,
        selEnd: Int,
        typingStyle: TypingStyleState
    ): TypingStyleState {
        val start = minOf(selStart, selEnd).coerceIn(0, block.text.length)
        val end = maxOf(selStart, selEnd).coerceIn(0, block.text.length)
        if (start == end) return typingStyle

        fun covered(kind: SpanStyleKind): Boolean =
            isRangeCovered(block.spans, start, end, kind, null)

        val highlightTone = block.spans
            .firstOrNull { it.kind == SpanStyleKind.HIGHLIGHT && it.start <= start && it.end >= end }
            ?.highlight

        return TypingStyleState(
            bold = covered(SpanStyleKind.BOLD),
            italic = covered(SpanStyleKind.ITALIC),
            underline = covered(SpanStyleKind.UNDERLINE),
            strikethrough = covered(SpanStyleKind.STRIKETHROUGH),
            highlight = highlightTone
        )
    }

    // ---- Internal span math helpers ----

    private data class TextDiff(val start: Int, val oldEnd: Int, val insertedLength: Int)

    private fun computeTextDiff(oldText: String, newText: String): TextDiff {
        var prefix = 0
        val minLen = minOf(oldText.length, newText.length)
        while (prefix < minLen && oldText[prefix] == newText[prefix]) {
            prefix++
        }
        var oldSuffix = oldText.length
        var newSuffix = newText.length
        while (oldSuffix > prefix && newSuffix > prefix && oldText[oldSuffix - 1] == newText[newSuffix - 1]) {
            oldSuffix--
            newSuffix--
        }
        return TextDiff(
            start = prefix,
            oldEnd = oldSuffix,
            insertedLength = newSuffix - prefix
        )
    }

    private fun shiftSpans(spans: List<RichSpan>, diff: TextDiff): List<RichSpan> {
        val delta = diff.insertedLength - (diff.oldEnd - diff.start)
        return spans.mapNotNull { span ->
            when {
                span.kind == SpanStyleKind.VERSE_REF -> null // always recomputed live
                span.end <= diff.start -> span
                span.start >= diff.oldEnd -> span.copy(start = span.start + delta, end = span.end + delta)
                span.start <= diff.start && span.end >= diff.oldEnd -> {
                    val newEnd = (span.end + delta).coerceAtLeast(span.start)
                    if (newEnd > span.start) span.copy(end = newEnd) else null
                }
                span.start >= diff.start && span.end <= diff.oldEnd -> null
                span.start < diff.start && span.end > diff.start -> {
                    if (diff.start > span.start) span.copy(end = diff.start) else null
                }
                else -> {
                    val newStart = diff.start + diff.insertedLength
                    val newEnd = span.end + delta
                    if (newEnd > newStart) span.copy(start = newStart, end = newEnd) else null
                }
            }
        }
    }

    private fun splitSpans(spans: List<RichSpan>, at: Int): Pair<List<RichSpan>, List<RichSpan>> {
        val left = mutableListOf<RichSpan>()
        val right = mutableListOf<RichSpan>()
        for (span in spans) {
            if (span.kind == SpanStyleKind.VERSE_REF) continue
            if (span.end <= at) {
                left += span
            } else if (span.start >= at) {
                right += span.copy(start = span.start - at, end = span.end - at)
            } else {
                left += span.copy(end = at)
                right += span.copy(start = 0, end = span.end - at)
            }
        }
        return left to right
    }

    private fun applyTypingStyle(
        spans: List<RichSpan>,
        start: Int,
        end: Int,
        typingStyle: TypingStyleState
    ): List<RichSpan> {
        var result = spans
        if (typingStyle.bold) result = addSpanAndMerge(result, RichSpan(start, end, SpanStyleKind.BOLD))
        if (typingStyle.italic) result = addSpanAndMerge(result, RichSpan(start, end, SpanStyleKind.ITALIC))
        if (typingStyle.underline) result = addSpanAndMerge(result, RichSpan(start, end, SpanStyleKind.UNDERLINE))
        if (typingStyle.strikethrough) result = addSpanAndMerge(result, RichSpan(start, end, SpanStyleKind.STRIKETHROUGH))
        typingStyle.highlight?.let { tone ->
            result = removeSpanRange(result, start, end, SpanStyleKind.HIGHLIGHT)
            result = addSpanAndMerge(result, RichSpan(start, end, SpanStyleKind.HIGHLIGHT, highlight = tone))
        }
        return result
    }

    private fun toggleSpanInList(
        spans: List<RichSpan>,
        start: Int,
        end: Int,
        kind: SpanStyleKind,
        highlightTone: HighlightTone?
    ): List<RichSpan> {
        if (kind == SpanStyleKind.HIGHLIGHT) {
            val withoutOld = removeSpanRange(spans, start, end, SpanStyleKind.HIGHLIGHT)
            if (highlightTone == null || isRangeCovered(spans, start, end, kind, highlightTone)) {
                return withoutOld
            }
            return addSpanAndMerge(withoutOld, RichSpan(start, end, kind, highlight = highlightTone))
        }
        return if (isRangeCovered(spans, start, end, kind, null)) {
            removeSpanRange(spans, start, end, kind)
        } else {
            addSpanAndMerge(spans, RichSpan(start, end, kind))
        }
    }

    private fun isRangeCovered(
        spans: List<RichSpan>,
        start: Int,
        end: Int,
        kind: SpanStyleKind,
        highlightTone: HighlightTone?
    ): Boolean {
        val matching = spans
            .filter { it.kind == kind && (highlightTone == null || it.highlight == highlightTone) }
            .sortedBy { it.start }
        var coveredUntil = start
        for (span in matching) {
            if (span.end <= coveredUntil) continue
            if (span.start > coveredUntil) return false
            coveredUntil = maxOf(coveredUntil, span.end)
            if (coveredUntil >= end) return true
        }
        return coveredUntil >= end
    }

    private fun removeSpanRange(
        spans: List<RichSpan>,
        start: Int,
        end: Int,
        kind: SpanStyleKind
    ): List<RichSpan> {
        val out = mutableListOf<RichSpan>()
        for (span in spans) {
            if (span.kind != kind || span.end <= start || span.start >= end) {
                out += span
            } else {
                if (span.start < start) out += span.copy(end = start)
                if (span.end > end) out += span.copy(start = end)
            }
        }
        return out
    }

    private fun addSpanAndMerge(spans: List<RichSpan>, newSpan: RichSpan): List<RichSpan> {
        if (newSpan.start >= newSpan.end) return spans
        val same = spans
            .filter { it.kind == newSpan.kind && it.highlight == newSpan.highlight }
            .plus(newSpan)
            .sortedBy { it.start }
        val others = spans.filterNot { it.kind == newSpan.kind && it.highlight == newSpan.highlight }

        val merged = mutableListOf<RichSpan>()
        for (span in same) {
            val last = merged.lastOrNull()
            if (last != null && span.start <= last.end) {
                merged[merged.lastIndex] = last.copy(end = maxOf(last.end, span.end))
            } else {
                merged += span
            }
        }
        return others + merged
    }

    private fun normalizeVerseRefsInBlock(
        block: RichBlock,
        cursorOffset: Int
    ): Triple<RichBlock, Int, Int> {
        val detected = VerseDetector.detectAll(block.text)
        if (detected.isEmpty()) return Triple(block, cursorOffset, 0)

        var text = block.text
        var spans = block.spans.filterNot { it.kind == SpanStyleKind.VERSE_REF }
        var cursor = cursorOffset
        var count = 0

        detected.asReversed().forEach { verse ->
            if (verse.rawText != verse.normalizedText &&
                verse.startIndex in 0..text.length &&
                verse.endIndex in verse.startIndex..text.length
            ) {
                val diff = TextDiff(
                    start = verse.startIndex,
                    oldEnd = verse.endIndex,
                    insertedLength = verse.normalizedText.length
                )
                text = text.replaceRange(verse.startIndex, verse.endIndex, verse.normalizedText)
                spans = shiftSpans(spans, diff)
                val delta = verse.normalizedText.length - (verse.endIndex - verse.startIndex)
                if (cursor >= verse.endIndex) {
                    cursor += delta
                } else if (cursor > verse.startIndex) {
                    cursor = verse.startIndex + verse.normalizedText.length
                }
                count++
            }
        }

        val updated = block.copy(
            text = text,
            spans = RichDocumentCodec.appendVerseSpans(text, spans)
        ).sanitized()
        return Triple(updated, cursor.coerceIn(0, text.length), count)
    }

    private fun toLowerRoman(number: Int): String {
        val values = listOf(
            10 to "x", 9 to "ix", 5 to "v", 4 to "iv", 1 to "i"
        )
        var n = number.coerceAtLeast(1)
        val sb = StringBuilder()
        for ((v, s) in values) {
            while (n >= v) {
                sb.append(s)
                n -= v
            }
        }
        return sb.toString()
    }
}
