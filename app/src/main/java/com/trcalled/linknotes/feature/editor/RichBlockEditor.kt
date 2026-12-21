package com.trcalled.linknotes.feature.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.richtext.RichBlock
import com.trcalled.linknotes.core.richtext.RichBlockType
import com.trcalled.linknotes.core.richtext.RichDocument
import com.trcalled.linknotes.core.richtext.RichTextEditorEngine
import com.trcalled.linknotes.core.theme.JetBrainsMonoFontFamily
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.NewsreaderFontFamily
import com.trcalled.linknotes.core.ui.IntegralChapterDivider

/**
 * Calm, block-by-block WYSIWYG Compose editor using strict 1:1 VisualTransformation
 * (OffsetMapping.Identity) per block so live bold/italic/underline/strike/highlight/verse
 * styles render natively without raw Markdown clutter or index crashes.
 */
@Composable
fun RichBlockEditorColumn(
    document: RichDocument,
    mode: NoteMode,
    focusedBlockId: String,
    selectionByBlock: Map<String, TextRange>,
    focusRequestToken: Int,
    onBlockFocused: (String, TextRange) -> Unit,
    onBlockTextChanged: (blockId: String, newText: String, newSelection: TextRange) -> Unit,
    onBackspaceAtStart: (blockId: String) -> Unit,
    onToggleCheckbox: (blockId: String) -> Unit,
    onRemoveDivider: (blockId: String) -> Unit,
    onFocusPreviousFromDivider: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val numberedLabels = remember(document.blocks) {
        RichTextEditorEngine.computeNumberedLabels(document.blocks)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        val isDocEmpty = document.isEffectivelyEmpty() && document.blocks.size == 1

        document.blocks.forEachIndexed { index, block ->
            if (block.type == RichBlockType.DIVIDER) {
                DividerBlockRow(
                    onRemove = { onRemoveDivider(block.id) }
                )
            } else {
                val showStarterHint = isDocEmpty && index == 0
                val isFocused = block.id == focusedBlockId
                val desiredSelection = selectionByBlock[block.id] ?: TextRange(block.text.length)

                RichEditableBlockRow(
                    block = block,
                    mode = mode,
                    numberedLabel = numberedLabels[block.id],
                    isFocused = isFocused,
                    desiredSelection = desiredSelection,
                    focusRequestToken = focusRequestToken,
                    showStarterHint = showStarterHint,
                    onFocused = { sel -> onBlockFocused(block.id, sel) },
                    onTextChanged = { newText, newSel -> onBlockTextChanged(block.id, newText, newSel) },
                    onBackspaceAtStart = { onBackspaceAtStart(block.id) },
                    onToggleCheckbox = { onToggleCheckbox(block.id) }
                )
            }
        }
    }
}

@Composable
private fun DividerBlockRow(
    onRemove: () -> Unit
) {
    val colors = LocalLinkColors.current
    var showRemove by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showRemove = !showRemove }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IntegralChapterDivider(modifier = Modifier.weight(1f))
        if (showRemove) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.surfaceSubtle,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onRemove)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Remove divider",
                    tint = colors.inkMuted,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun RichEditableBlockRow(
    block: RichBlock,
    mode: NoteMode,
    numberedLabel: String?,
    isFocused: Boolean,
    desiredSelection: TextRange,
    focusRequestToken: Int,
    showStarterHint: Boolean,
    onFocused: (TextRange) -> Unit,
    onTextChanged: (String, TextRange) -> Unit,
    onBackspaceAtStart: () -> Unit,
    onToggleCheckbox: () -> Unit
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val focusRequester = remember(block.id) { FocusRequester() }

    // Keep local TextFieldValue strictly synchronized with block.text and safe clamped selection
    var fieldValue by remember(block.id) {
        val safeSel = TextRange(
            desiredSelection.start.coerceIn(0, block.text.length),
            desiredSelection.end.coerceIn(0, block.text.length)
        )
        mutableStateOf(TextFieldValue(text = block.text, selection = safeSel))
    }

    // Sync external edits (Undo/Redo, Tidy, live triggers, verse inserts, selection toggles)
    LaunchedEffect(block.text, desiredSelection, focusRequestToken) {
        val safeSel = TextRange(
            desiredSelection.start.coerceIn(0, block.text.length),
            desiredSelection.end.coerceIn(0, block.text.length)
        )
        if (fieldValue.text != block.text || (isFocused && fieldValue.selection != safeSel && focusRequestToken > 0)) {
            fieldValue = TextFieldValue(
                text = block.text,
                selection = if (fieldValue.text != block.text) safeSel else fieldValue.selection.let {
                    if (focusRequestToken > 0) safeSel else TextRange(
                        it.start.coerceIn(0, block.text.length),
                        it.end.coerceIn(0, block.text.length)
                    )
                }
            )
        }
    }

    LaunchedEffect(isFocused, focusRequestToken) {
        if (isFocused && focusRequestToken > 0) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val baseBodyStyle: TextStyle = if (mode == NoteMode.OUTLINE && block.type == RichBlockType.PARAGRAPH) {
        styles.noteBody.copy(fontFamily = JetBrainsMonoFontFamily, fontFeatureSettings = "tnum")
    } else {
        styles.noteBody
    }

    val textStyle = when (block.type) {
        RichBlockType.HEADING_1 -> MaterialTheme.typography.headlineMedium.copy(
            fontFamily = NewsreaderFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 23.sp,
            lineHeight = 30.sp,
            color = colors.inkPrimary
        )
        RichBlockType.HEADING_2 -> MaterialTheme.typography.titleLarge.copy(
            fontFamily = NewsreaderFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 18.5.sp,
            lineHeight = 25.sp,
            color = colors.inkPrimary
        )
        RichBlockType.CALLOUT -> styles.scriptureQuote.copy(
            fontFamily = NewsreaderFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 16.5.sp,
            lineHeight = 25.sp,
            color = colors.inkPrimary
        )
        RichBlockType.CHECKBOX -> baseBodyStyle.copy(
            color = if (block.checked) colors.inkMuted else colors.inkPrimary
        )
        else -> baseBodyStyle.copy(color = colors.inkPrimary)
    }

    val visualTransformation = remember(block.spans, colors, block.checked, block.type) {
        RichSpanVisualTransformation(
            spans = block.spans,
            colors = colors,
            isCheckedCheckbox = block.type == RichBlockType.CHECKBOX && block.checked
        )
    }

    val indentPadding = (block.indent * 22).dp
    val topPadding = when (block.type) {
        RichBlockType.HEADING_1 -> 14.dp
        RichBlockType.HEADING_2 -> 10.dp
        RichBlockType.CALLOUT -> 6.dp
        else -> 2.dp
    }
    val bottomPadding = when (block.type) {
        RichBlockType.HEADING_1 -> 4.dp
        RichBlockType.HEADING_2 -> 2.dp
        RichBlockType.CALLOUT -> 6.dp
        else -> 2.dp
    }

    val placeholderText = when {
        showStarterHint -> "Write freely… Try \"- \", \"[] \", \"# \", \">> \", \"---\", or \"jn 3 16\"."
        block.type == RichBlockType.HEADING_1 -> "Heading"
        block.type == RichBlockType.HEADING_2 -> "Subheading"
        block.type == RichBlockType.CALLOUT -> "Key takeaway or verse thought…"
        block.type == RichBlockType.CHECKBOX -> "To-do or next step…"
        else -> ""
    }

    val fieldModifier = Modifier
        .fillMaxWidth()
        .focusRequester(focusRequester)
        .onFocusChanged { state ->
            if (state.isFocused) {
                onFocused(fieldValue.selection)
            }
        }
        .onPreviewKeyEvent { event ->
            if (event.type == KeyEventType.KeyDown &&
                event.key == Key.Backspace &&
                fieldValue.selection.collapsed &&
                fieldValue.selection.start == 0
            ) {
                onBackspaceAtStart()
                true
            } else {
                false
            }
        }

    val editableBox: @Composable (Modifier) -> Unit = { boxMod ->
        Box(modifier = boxMod) {
            if (block.text.isEmpty() && placeholderText.isNotEmpty()) {
                Text(
                    text = placeholderText,
                    style = textStyle,
                    color = colors.inkMuted.copy(alpha = 0.6f)
                )
            }
            BasicTextField(
                value = fieldValue,
                onValueChange = { incoming ->
                    fieldValue = incoming
                    onTextChanged(incoming.text, incoming.selection)
                },
                textStyle = textStyle,
                cursorBrush = SolidColor(colors.accent),
                visualTransformation = visualTransformation,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                modifier = fieldModifier
            )
        }
    }

    when (block.type) {
        RichBlockType.CALLOUT -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = indentPadding, top = topPadding, bottom = bottomPadding)
                    .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
                    .background(colors.accentContainer.copy(alpha = if (colors.isDark) 0.22f else 0.35f))
                    .padding(end = 12.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .defaultMinSize(minHeight = 24.dp)
                        .padding(vertical = 2.dp)
                        .background(colors.accent, RoundedCornerShape(999.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                editableBox(Modifier.weight(1f))
            }
        }

        RichBlockType.BULLET -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = indentPadding, top = topPadding, bottom = bottomPadding),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = if (block.indent == 0) "•" else if (block.indent == 1) "◦" else "▪",
                    style = baseBodyStyle.copy(fontWeight = FontWeight.Bold),
                    color = colors.accentText,
                    modifier = Modifier
                        .width(22.dp)
                        .padding(start = 4.dp)
                )
                editableBox(Modifier.weight(1f))
            }
        }

        RichBlockType.NUMBERED -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = indentPadding, top = topPadding, bottom = bottomPadding),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = numberedLabel ?: "1.",
                    style = baseBodyStyle.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.accentText,
                    modifier = Modifier.width(28.dp)
                )
                editableBox(Modifier.weight(1f))
            }
        }

        RichBlockType.CHECKBOX -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = indentPadding, top = topPadding, bottom = bottomPadding),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 30.dp, height = 26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleCheckbox),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (block.checked) colors.accent else colors.surface.copy(alpha = 0.7f),
                        border = BorderStroke(
                            width = 1.2.dp,
                            color = if (block.checked) colors.accent else colors.inkMuted.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.size(19.dp)
                    ) {
                        if (block.checked) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Checked",
                                    tint = colors.onAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
                editableBox(Modifier.weight(1f))
            }
        }

        else -> {
            editableBox(
                Modifier
                    .fillMaxWidth()
                    .padding(start = indentPadding, top = topPadding, bottom = bottomPadding)
            )
        }
    }
}
