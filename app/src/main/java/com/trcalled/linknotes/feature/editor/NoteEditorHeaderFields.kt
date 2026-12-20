package com.trcalled.linknotes.feature.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.ui.LinkSurfaceCard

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
        if (parts.isEmpty()) "Add speaker, passage, or tags" else parts.joinToString(" · ")
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.outlineSoft,
        focusedTextColor = colors.inkPrimary,
        unfocusedTextColor = colors.inkPrimary,
        focusedLabelColor = colors.accentText,
        unfocusedLabelColor = colors.inkMuted,
        cursorColor = colors.accent
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Collapsible summary pill
        LinkSurfaceCard(
            shape = RoundedCornerShape(16.dp),
            strong = false,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpanded)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = summaryHint,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkSecondary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Hide note details" else "Show note details",
                    tint = colors.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            LinkSurfaceCard(
                shape = RoundedCornerShape(20.dp),
                strong = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = passage,
                        onValueChange = onPassageChange,
                        label = { Text("Main Passage") },
                        placeholder = { Text(mode.defaultPassageHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        trailingIcon = {
                            val parsed = VerseDetector.detectFirst(passage)
                            if (parsed != null) {
                                IconButton(onClick = { onVerseClick(parsed) }) {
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = speaker,
                                onValueChange = onSpeakerChange,
                                label = { Text("Speaker") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = series,
                                onValueChange = onSeriesChange,
                                label = { Text(if (mode == NoteMode.CONFERENCE) "Track" else "Series") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedTextField(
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
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = keyVerse,
                        onValueChange = onKeyVerseChange,
                        label = { Text("Key Verse") },
                        placeholder = { Text("Tap any detected verse below to pin it here") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        trailingIcon = {
                            val parsed = VerseDetector.detectFirst(keyVerse)
                            if (parsed != null) {
                                IconButton(onClick = { onVerseClick(parsed) }) {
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

                    // Tags editor
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (tags.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                tags.forEach { tag ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.accentContainer
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .clickable { onRemoveTag(tag) }
                                                .padding(horizontal = 9.dp, vertical = 4.dp),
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = tagInput,
                                onValueChange = { tagInput = it },
                                label = { Text("Add a tag") },
                                placeholder = { Text("Grace, Prayer, Faith…") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.accentContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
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
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }

                    // Collapsible Mode-specific Guided Sections (e.g., SOAP for Devotion)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.outlineSoft),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showSections = !showSections }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (mode == NoteMode.DEVOTION) "SOAP reflection boxes" else "${mode.shortLabel} sections",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = if (showSections) "Hide" else "Show",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.accentText
                            )
                        }
                    }

                    AnimatedVisibility(visible = showSections) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Spacer(modifier = Modifier.height(2.dp))
                            mode.suggestedSections.forEach { sectionLabel ->
                                OutlinedTextField(
                                    value = sections[sectionLabel].orEmpty(),
                                    onValueChange = { onSectionChange(sectionLabel, it) },
                                    label = { Text(sectionLabel) },
                                    minLines = 2,
                                    maxLines = 5,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
