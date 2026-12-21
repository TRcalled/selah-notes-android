package com.trcalled.linknotes.core.richtext

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

@Serializable
enum class RichBlockType {
    PARAGRAPH,
    HEADING_1,
    HEADING_2,
    BULLET,
    NUMBERED,
    CHECKBOX,
    CALLOUT,
    DIVIDER
}

@Serializable
enum class SpanStyleKind {
    BOLD,
    ITALIC,
    UNDERLINE,
    STRIKETHROUGH,
    HIGHLIGHT,
    VERSE_REF
}

@Serializable
enum class HighlightTone(val label: String) {
    WARM_AMBER("Amber"),
    SOFT_BLUE("Blue"),
    SAGE("Sage"),
    ROSE("Rose");

    fun next(): HighlightTone? = when (this) {
        WARM_AMBER -> SOFT_BLUE
        SOFT_BLUE -> SAGE
        SAGE -> ROSE
        ROSE -> null
    }
}

@Immutable
@Serializable
data class RichSpan(
    val start: Int,
    val end: Int,
    val kind: SpanStyleKind,
    val highlight: HighlightTone? = null,
    val verseRef: String? = null
) {
    fun clampedTo(maxLength: Int): RichSpan? {
        val safeStart = start.coerceIn(0, maxLength)
        val safeEnd = end.coerceIn(0, maxLength)
        if (safeStart >= safeEnd) return null
        return if (safeStart == start && safeEnd == end) this else copy(start = safeStart, end = safeEnd)
    }
}

@Immutable
@Serializable
data class RichBlock(
    val id: String = nextBlockId(),
    val type: RichBlockType = RichBlockType.PARAGRAPH,
    val text: String = "",
    val spans: List<RichSpan> = emptyList(),
    val checked: Boolean = false,
    val indent: Int = 0
) {
    fun sanitized(): RichBlock {
        if (type == RichBlockType.DIVIDER) {
            return copy(text = "", spans = emptyList(), checked = false, indent = 0)
        }
        val safeIndent = indent.coerceIn(0, MAX_INDENT)
        val safeSpans = spans.mapNotNull { it.clampedTo(text.length) }
        return if (safeIndent == indent && safeSpans == spans) this
        else copy(indent = safeIndent, spans = safeSpans)
    }

    companion object {
        const val MAX_INDENT = 3

        fun nextBlockId(): String = "b_${UUID.randomUUID().toString().replace("-", "").take(12)}"
    }
}

@Immutable
@Serializable
data class RichDocument(
    val version: Int = CURRENT_VERSION,
    val blocks: List<RichBlock> = listOf(RichBlock())
) {
    fun normalized(): RichDocument {
        val cleaned = blocks.map { it.sanitized() }
        return if (cleaned.isEmpty()) {
            copy(version = CURRENT_VERSION, blocks = listOf(RichBlock()))
        } else {
            copy(version = CURRENT_VERSION, blocks = cleaned)
        }
    }

    fun isEffectivelyEmpty(): Boolean {
        return blocks.all { it.type != RichBlockType.DIVIDER && it.text.isBlank() }
    }

    companion object {
        const val CURRENT_VERSION = 1

        fun empty(): RichDocument = RichDocument(blocks = listOf(RichBlock()))
    }
}

object RichDocumentSerializer {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        explicitNulls = false
    }

    fun encode(document: RichDocument): String {
        val normalized = document.normalized()
        return runCatching { json.encodeToString(normalized) }.getOrDefault("")
    }

    fun decodeOrNull(rawJson: String): RichDocument? {
        if (rawJson.isBlank()) return null
        return runCatching { json.decodeFromString<RichDocument>(rawJson).normalized() }.getOrNull()
    }

    fun decodeOrParseLegacy(richContentJson: String, legacyBody: String): RichDocument {
        decodeOrNull(richContentJson)?.let { return it }
        return RichDocumentCodec.parseLegacyText(legacyBody)
    }
}
