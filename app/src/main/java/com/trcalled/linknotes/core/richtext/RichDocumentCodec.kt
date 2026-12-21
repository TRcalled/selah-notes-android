package com.trcalled.linknotes.core.richtext

import com.trcalled.linknotes.core.bible.VerseDetector

/**
 * Converts between RichDocument and plain readable text / Markdown for
 * backwards compatibility, Search, Backup, Mentor Check-In, and Remember & Reflect.
 */
object RichDocumentCodec {

    private val heading1Regex = Regex("^#\\s+(.*)$")
    private val heading2Regex = Regex("^##\\s+(.*)$")
    private val dividerRegex = Regex("^\\s*(?:---|\\*\\*\\*|∫)\\s*$")
    private val calloutRegex = Regex("^(\\s*)(?:>>|»|->)\\s*(.*)$")
    private val checkboxRegex = Regex("^(\\s*)(?:\\[([ xX])]\\s+|([☐☑])\\s*)(.*)$")
    private val bulletRegex = Regex("^(\\s*)(?:[-*•])\\s+(.*)$")
    private val numberedRegex = Regex("^(\\s*)(\\d+)[.)]\\s+(.*)$")

    /**
     * Produces clean readable text synced back to NoteEntity.body so existing
     * search, backup summaries, mentor check-ins, and Remember & Reflect keep working.
     */
    fun toPlainText(document: RichDocument): String {
        val doc = document.normalized()
        val counters = IntArray(RichBlock.MAX_INDENT + 1)

        return doc.blocks.joinToString("\n") { block ->
            val indentPrefix = "  ".repeat(block.indent.coerceIn(0, RichBlock.MAX_INDENT))
            when (block.type) {
                RichBlockType.PARAGRAPH -> {
                    counters.fill(0)
                    if (block.text.isEmpty()) "" else indentPrefix + block.text
                }
                RichBlockType.HEADING_1 -> {
                    counters.fill(0)
                    block.text
                }
                RichBlockType.HEADING_2 -> {
                    counters.fill(0)
                    block.text
                }
                RichBlockType.BULLET -> {
                    counters.fill(0)
                    "$indentPrefix• ${block.text}"
                }
                RichBlockType.NUMBERED -> {
                    val lvl = block.indent.coerceIn(0, RichBlock.MAX_INDENT)
                    for (i in (lvl + 1) until counters.size) counters[i] = 0
                    counters[lvl] += 1
                    "$indentPrefix${counters[lvl]}. ${block.text}"
                }
                RichBlockType.CHECKBOX -> {
                    counters.fill(0)
                    val box = if (block.checked) "☑" else "☐"
                    "$indentPrefix$box ${block.text}"
                }
                RichBlockType.CALLOUT -> {
                    counters.fill(0)
                    ">> ${block.text}"
                }
                RichBlockType.DIVIDER -> {
                    counters.fill(0)
                    "---"
                }
            }
        }
    }

    /**
     * Exports a RichDocument to clean Markdown preserving headings, lists, checkboxes,
     * callouts, dividers, and inline formatting tokens.
     */
    fun toMarkdown(document: RichDocument): String {
        val doc = document.normalized()
        val counters = IntArray(RichBlock.MAX_INDENT + 1)

        return doc.blocks.joinToString("\n") { block ->
            val indentPrefix = "  ".repeat(block.indent.coerceIn(0, RichBlock.MAX_INDENT))
            val styledText = encodeInlineMarkdown(block.text, block.spans)
            when (block.type) {
                RichBlockType.PARAGRAPH -> {
                    counters.fill(0)
                    if (styledText.isEmpty()) "" else indentPrefix + styledText
                }
                RichBlockType.HEADING_1 -> {
                    counters.fill(0)
                    "# $styledText"
                }
                RichBlockType.HEADING_2 -> {
                    counters.fill(0)
                    "## $styledText"
                }
                RichBlockType.BULLET -> {
                    counters.fill(0)
                    "$indentPrefix- $styledText"
                }
                RichBlockType.NUMBERED -> {
                    val lvl = block.indent.coerceIn(0, RichBlock.MAX_INDENT)
                    for (i in (lvl + 1) until counters.size) counters[i] = 0
                    counters[lvl] += 1
                    "$indentPrefix${counters[lvl]}. $styledText"
                }
                RichBlockType.CHECKBOX -> {
                    counters.fill(0)
                    val mark = if (block.checked) "x" else " "
                    "$indentPrefix[$mark] $styledText"
                }
                RichBlockType.CALLOUT -> {
                    counters.fill(0)
                    ">> $styledText"
                }
                RichBlockType.DIVIDER -> {
                    counters.fill(0)
                    "---"
                }
            }
        }
    }

    /**
     * Parses legacy plain text or Markdown into a structured RichDocument,
     * preserving headings, bullets, numbered outlines, checkboxes, callouts, dividers,
     * basic inline markers (**bold**, *italic*, __underline__, ~~strike~~), and detected verses.
     */
    fun parseLegacyText(raw: String): RichDocument {
        if (raw.isEmpty()) return RichDocument.empty()

        val lines = raw.replace("\r\n", "\n").split("\n")
        val blocks = lines.map { rawLine ->
            parseSingleLine(rawLine)
        }
        return RichDocument(blocks = blocks).normalized()
    }

    private fun parseSingleLine(rawLine: String): RichBlock {
        if (dividerRegex.matches(rawLine)) {
            return RichBlock(type = RichBlockType.DIVIDER)
        }

        heading2Regex.matchEntire(rawLine)?.let { match ->
            val (clean, spans) = parseInlineFormatting(match.groupValues[1])
            return RichBlock(
                type = RichBlockType.HEADING_2,
                text = clean,
                spans = appendVerseSpans(clean, spans)
            )
        }

        heading1Regex.matchEntire(rawLine)?.let { match ->
            val (clean, spans) = parseInlineFormatting(match.groupValues[1])
            return RichBlock(
                type = RichBlockType.HEADING_1,
                text = clean,
                spans = appendVerseSpans(clean, spans)
            )
        }

        calloutRegex.matchEntire(rawLine)?.let { match ->
            val indent = computeIndentLevel(match.groupValues[1])
            val (clean, spans) = parseInlineFormatting(match.groupValues[2])
            return RichBlock(
                type = RichBlockType.CALLOUT,
                text = clean,
                spans = appendVerseSpans(clean, spans),
                indent = indent
            )
        }

        checkboxRegex.matchEntire(rawLine)?.let { match ->
            val indent = computeIndentLevel(match.groupValues[1])
            val checked = match.groupValues[2].equals("x", ignoreCase = true) || match.groupValues[3] == "☑"
            val (clean, spans) = parseInlineFormatting(match.groupValues[4])
            return RichBlock(
                type = RichBlockType.CHECKBOX,
                text = clean,
                spans = appendVerseSpans(clean, spans),
                checked = checked,
                indent = indent
            )
        }

        numberedRegex.matchEntire(rawLine)?.let { match ->
            val indent = computeIndentLevel(match.groupValues[1])
            val (clean, spans) = parseInlineFormatting(match.groupValues[3])
            return RichBlock(
                type = RichBlockType.NUMBERED,
                text = clean,
                spans = appendVerseSpans(clean, spans),
                indent = indent
            )
        }

        bulletRegex.matchEntire(rawLine)?.let { match ->
            val indent = computeIndentLevel(match.groupValues[1])
            val (clean, spans) = parseInlineFormatting(match.groupValues[2])
            return RichBlock(
                type = RichBlockType.BULLET,
                text = clean,
                spans = appendVerseSpans(clean, spans),
                indent = indent
            )
        }

        val leadingSpaces = rawLine.takeWhile { it == ' ' || it == '\t' }
        val indent = computeIndentLevel(leadingSpaces)
        val content = if (indent > 0) rawLine.substring(leadingSpaces.length) else rawLine
        val (clean, spans) = parseInlineFormatting(content)
        return RichBlock(
            type = RichBlockType.PARAGRAPH,
            text = clean,
            spans = appendVerseSpans(clean, spans),
            indent = indent
        )
    }

    private fun computeIndentLevel(whitespace: String): Int {
        if (whitespace.isEmpty()) return 0
        var width = 0
        for (ch in whitespace) {
            width += if (ch == '\t') 2 else 1
        }
        return (width / 2).coerceIn(0, RichBlock.MAX_INDENT)
    }

    private val inlineTokenRegex = Regex(
        pattern = """(\*\*[^*\n]+\*\*)|(__[^_\n]+__)|(~~[^~\n]+~~)|(\*[^*\n]+\*)"""
    )

    internal fun parseInlineFormatting(input: String): Pair<String, List<RichSpan>> {
        if (input.isEmpty()) return "" to emptyList()
        val builder = StringBuilder()
        val spans = mutableListOf<RichSpan>()
        var cursor = 0

        for (match in inlineTokenRegex.findAll(input)) {
            if (match.range.first > cursor) {
                builder.append(input, cursor, match.range.first)
            }
            val token = match.value
            val (kind, inner) = when {
                token.startsWith("**") && token.endsWith("**") && token.length > 4 ->
                    SpanStyleKind.BOLD to token.substring(2, token.length - 2)
                token.startsWith("__") && token.endsWith("__") && token.length > 4 ->
                    SpanStyleKind.UNDERLINE to token.substring(2, token.length - 2)
                token.startsWith("~~") && token.endsWith("~~") && token.length > 4 ->
                    SpanStyleKind.STRIKETHROUGH to token.substring(2, token.length - 2)
                token.startsWith("*") && token.endsWith("*") && token.length > 2 ->
                    SpanStyleKind.ITALIC to token.substring(1, token.length - 1)
                else -> null to token
            }
            val start = builder.length
            builder.append(inner)
            val end = builder.length
            if (kind != null && start < end) {
                spans += RichSpan(start = start, end = end, kind = kind)
            }
            cursor = match.range.last + 1
        }

        if (cursor < input.length) {
            builder.append(input, cursor, input.length)
        }
        return builder.toString() to spans
    }

    internal fun encodeInlineMarkdown(text: String, spans: List<RichSpan>): String {
        if (text.isEmpty() || spans.isEmpty()) return text
        val relevant = spans
            .mapNotNull { it.clampedTo(text.length) }
            .filter {
                it.kind == SpanStyleKind.BOLD ||
                    it.kind == SpanStyleKind.ITALIC ||
                    it.kind == SpanStyleKind.UNDERLINE ||
                    it.kind == SpanStyleKind.STRIKETHROUGH
            }
        if (relevant.isEmpty()) return text

        val boundaries = sortedSetOf(0, text.length)
        relevant.forEach {
            boundaries += it.start
            boundaries += it.end
        }
        val points = boundaries.toList()
        val sb = StringBuilder()

        for (i in 0 until points.size - 1) {
            val s = points[i]
            val e = points[i + 1]
            if (s >= e) continue
            val segment = text.substring(s, e)
            val active = relevant.filter { it.start <= s && it.end >= e }.map { it.kind }.toSet()
            var wrapped = segment
            if (SpanStyleKind.ITALIC in active) wrapped = "*$wrapped*"
            if (SpanStyleKind.BOLD in active) wrapped = "**$wrapped**"
            if (SpanStyleKind.UNDERLINE in active) wrapped = "__${wrapped}__"
            if (SpanStyleKind.STRIKETHROUGH in active) wrapped = "~~${wrapped}~~"
            sb.append(wrapped)
        }
        return sb.toString()
    }

    fun appendVerseSpans(text: String, existingSpans: List<RichSpan>): List<RichSpan> {
        val nonVerse = existingSpans.filterNot { it.kind == SpanStyleKind.VERSE_REF }
        if (text.isBlank()) return nonVerse
        val verseSpans = VerseDetector.detectAll(text).mapNotNull { verse ->
            RichSpan(
                start = verse.startIndex,
                end = verse.endIndex,
                kind = SpanStyleKind.VERSE_REF,
                verseRef = verse.normalizedText
            ).clampedTo(text.length)
        }
        return nonVerse + verseSpans
    }
}
