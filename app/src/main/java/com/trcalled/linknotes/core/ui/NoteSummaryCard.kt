package com.trcalled.linknotes.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteSummaryCard(
    note: NoteEntity,
    onOpenNote: (Long) -> Unit,
    onVerseClick: (DetectedVerse) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current

    val snippet = remember(note.body, note.structuredSectionsJson) {
        val cleanBody = note.body
            .lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() }
            ?.removePrefix(">> ")
            .orEmpty()
        cleanBody
    }

    val verseChips = remember(note.keyVerse, note.passage, note.body) {
        val combined = listOf(note.keyVerse, note.passage, note.body).joinToString(" · ")
        VerseDetector.detectUniqueNormalized(combined).take(3)
    }

    val metaLine = remember(note.speaker, note.series, note.churchOrEvent) {
        listOf(note.speaker, note.series, note.churchOrEvent)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
    }

    val dateLabel = remember(note.updatedAtEpochMs) {
        FriendlyDateFormatter.formatRelativeDate(note.updatedAtEpochMs)
    }

    LinkSurfaceCard(
        modifier = modifier
            .fillMaxWidth()
            .tactileScaleClick(pressedScale = 0.98f) { onOpenNote(note.id) },
        shape = RoundedCornerShape(22.dp),
        strong = true
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.accentContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = note.mode.icon(),
                                contentDescription = null,
                                tint = colors.onAccentContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = note.mode.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onAccentContainer
                            )
                        }
                    }

                    if (note.isPinnedToReflect) {
                        Icon(
                            imageVector = Icons.Outlined.Bookmark,
                            contentDescription = "Saved to Remember & Reflect",
                            tint = colors.accentText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkMuted
                )
            }

            Text(
                text = note.title.ifBlank { "Untitled ${note.mode.shortLabel}" },
                style = styles.cardTitle,
                color = colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (metaLine.isNotBlank()) {
                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accentText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (snippet.isNotBlank()) {
                Text(
                    text = snippet,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (verseChips.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    verseChips.forEach { verse ->
                        VersePillChip(
                            text = verse.normalizedText,
                            onClick = { onVerseClick(verse) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VersePillChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.surfaceSubtle.copy(alpha = if (colors.isGlass) 0.78f else 1f),
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.28f)),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(RoundedCornerShape(2.5.dp))
                    .background(colors.accent)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = text,
                style = styles.scriptureReference,
                color = colors.accentText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: @Composable () -> Unit,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current

    LinkSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        strong = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.accentContainer),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Text(
                text = title,
                style = styles.cardTitle,
                color = colors.inkPrimary
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkMuted
            )
            if (actionLabel != null && onAction != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.accentContainer,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .tactileScaleClick(onClick = onAction)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = colors.onAccentContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onAccentContainer
                        )
                    }
                }
            }
        }
    }
}
