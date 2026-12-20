package com.trcalled.linknotes.feature.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.ui.HairlineDivider
import com.trcalled.linknotes.core.ui.LinkEaseOutQuart

/**
 * Flat, borderless editorial metadata drawer directly on the paper/vellum canvas.
 * Eliminates nested cards in favor of clean underline TextFields and 0.8dp hairlines.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteEditorHeaderFields(
    mode: NoteMode,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    speaker: String,
    onSpeakerChange: (String) -> Unit,
    series: String,
    onSeriesChange: (String) -> Unit,
    churchOrEvent: String,
    onChurchOrEventChange: (String) -> Unit,
    passage: String,
    onPassageChange: (String) -> Unit,
    keyVerse: String,
    onKeyVerseChange: (String) -> Unit,
    tags: List<String>,
    onAddTag: (String) -> Unit,
    onRemoveTag: (String) -> Unit,
    sections: Map<String, String>,
    onSectionChange: (String, String) -> Unit,
    onVerseClick: (DetectedVerse) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    var showSections by remember(mode) { mutableStateOf(mode == NoteMode.DEVOTION) }
    var tagInput by remember { mutableStateOf("") }

    val summaryHint = remember(speaker, series, churchOrEvent, passage, keyVerse, tags) {
        val parts = listOfNotNull(
            passage.takeIf { it.isNotBlank() },
            keyVerse.takeIf { it.isNotBlank() },
            speaker.takeIf { it.isNotBlank() },
            series.takeIf { it.isNotBlank() },
            churchOrEvent.takeIf { it.isNotBlank() },
            if (tags.isNotEmpty()) "${tags.size} ${if (tags.size == 1) "tag" else "tags"}" else null
        )
        if (parts.isEmpty()) "Add passage, speaker, or tags" else parts.joinToString(" · ")
    }

    val underlineFieldColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        focusedIndicatorColor = colors.accent,
        unfocusedIndicatorColor = colors.outlineSoft.copy(alpha = 0.72f),
        focusedTextColor = colors.inkPrimary,
        unfocusedTextColor = colors.inkPrimary,
        focusedLabelColor = colors.accentText,
        unfocusedLabelColor = colors.inkMuted,
        focusedPlaceholderColor = colors.inkMuted.copy(alpha = 0.65f),
        unfocusedPlaceholderColor = colors.inkMuted.copy(alpha = 0.65f),
        cursorColor = colors.accent
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // Sleek 1-line hairline-bordered summary strip (48dp touch height)
        HairlineDivider(alpha = 0.45f)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clickable(onClick = onToggleExpanded)
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = summaryHint,
                style = MaterialTheme.typography.labelLarge,
                color = if (summaryHint.startsWith("Add ")) colors.inkMuted else colors.accentText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "Hide note details" else "Show note details",
                tint = colors.inkMuted,
                modifier = Modifier.size(19.dp)
            )
        }
        HairlineDivider(alpha = 0.45f)

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(220, easing = LinkEaseOutQuart)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(180, easing = LinkEaseOutQuart)) + fadeOut(tween(140))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = passage,
                    onValueChange = onPassageChange,
                    label = { Text("Main Passage") },
                    placeholder = { Text(mode.defaultPassageHint) },
                    singleLine = true,
                    colors = underlineFieldColors,
                    trailingIcon = {
                        val parsed = VerseDetector.detectFirst(passage)
                        if (parsed != null) {
                            IconButton(
                                onClick = { onVerseClick(parsed) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = "Open passage in Blue Letter Bible",
                                    tint = colors.accentText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (mode == NoteMode.SERMON || mode == NoteMode.CONFERENCE || mode == NoteMode.OUTLINE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextField(
                            value = speaker,
                            onValueChange = onSpeakerChange,
                            label = { Text("Speaker") },
                            singleLine = true,
                            colors = underlineFieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        TextField(
                            value = series,
                            onValueChange = onSeriesChange,
                            label = { Text(if (mode == NoteMode.CONFERENCE) "Track" else "Series") },
                            singleLine = true,
                            colors = underlineFieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                TextField(
                    value = churchOrEvent,
                    onValueChange = onChurchOrEventChange,
                    label = {
                        Text(
                            when (mode) {
                                NoteMode.CONFERENCE -> "Event / Conference"
                                NoteMode.BIBLE_STUDY -> "Small Group / Location"
                                NoteMode.DEVOTION -> "Where I spent time (optional)"
                                else -> "Church / Event"
                            }
                        )
                    },
                    singleLine = true,
                    colors = underlineFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                TextField(
                    value = keyVerse,
                    onValueChange = onKeyVerseChange,
                    label = { Text("Key Verse") },
                    placeholder = { Text("Tap any detected verse below to pin it here") },
                    singleLine = true,
                    colors = underlineFieldColors,
                    trailingIcon = {
                        val parsed = VerseDetector.detectFirst(keyVerse)
                        if (parsed != null) {
                            IconButton(
                                onClick = { onVerseClick(parsed) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = "Open key verse in Blue Letter Bible",
                                    tint = colors.accentText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Tags editor (flat pills + underline input)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (tags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.accentContainer.copy(alpha = 0.72f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clickable { onRemoveTag(tag) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "#$tag",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.onAccentContainer
                                        )
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Remove tag $tag",
                                            tint = colors.onAccentContainer,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextField(
                            value = tagInput,
                            onValueChange = { tagInput = it },
                            label = { Text("Add a tag") },
                            placeholder = { Text("Grace, Prayer, Faith…") },
                            singleLine = true,
                            colors = underlineFieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.accentContainer,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 56.dp, minHeight = 44.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    val cleaned = tagInput.trim().removePrefix("#")
                                    if (cleaned.isNotEmpty()) {
                                        onAddTag(cleaned)
                                        tagInput = ""
                                    }
                                }
                        ) {
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onAccentContainer,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }

                // Guided reflection sections toggle (flat hairline row)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { showSections = !showSections }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (mode == NoteMode.DEVOTION) "SOAP reflection boxes" else "${mode.shortLabel} sections",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = if (showSections) "Hide" else "Show",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accentText
                    )
                }

                AnimatedVisibility(visible = showSections) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        mode.suggestedSections.forEach { sectionLabel ->
                            TextField(
                                value = sections[sectionLabel].orEmpty(),
                                onValueChange = { onSectionChange(sectionLabel, it) },
                                label = { Text(sectionLabel) },
                                minLines = 2,
                                maxLines = 5,
                                colors = underlineFieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                HairlineDivider(alpha = 0.45f)
            }
        }
    }
}
