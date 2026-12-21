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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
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
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.NewsreaderFontFamily

/**
 * Real editorial note card (`16dp` continuous radius, `0.8dp` hairline) for Recent Notes on Home.
 * Shows mode label, tabular JetBrains Mono date, balanced Newsreader title, 2-line excerpt,
 * and tappable inline verse chips (`8dp` radius).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteEditorialCard(
    note: NoteEntity,
    onOpenNote: (Long) -> Unit,
    onVerseClick: (DetectedVerse) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current

    val snippet = remember(note.body) {
        note.body
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .replace(">> ", "")
            .take(180)
    }

    val verseChips = remember(note.keyVerse, note.passage, note.body) {
        val combined = listOf(note.keyVerse, note.passage, note.body).joinToString(" · ")
        VerseDetector.detectUniqueNormalized(combined).take(3)
    }

    val dateLabel = remember(note.updatedAtEpochMs) {
        FriendlyDateFormatter.formatRelativeDate(note.updatedAtEpochMs)
    }

    LinkSurfaceCard(
        modifier = modifier
            .fillMaxWidth()
            .tactileScaleClick(pressedScale = 0.985f) { onOpenNote(note.id) },
        shape = RoundedCornerShape(16.dp),
        strong = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                    Icon(
                        imageVector = note.mode.icon(),
                        contentDescription = null,
                        tint = colors.accentText,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = note.mode.shortLabel,
                        style = styles.editorialKicker,
                        color = colors.inkMuted
                    )
                    if (note.isPinnedToReflect) {
                        Icon(
                            imageVector = Icons.Outlined.Bookmark,
                            contentDescription = "Saved to A quiet pause",
                            tint = colors.accentText,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Text(
                    text = dateLabel,
                    style = styles.monoMeta,
                    color = colors.inkMuted
                )
            }

            Text(
                text = note.title.ifBlank { "Untitled ${note.mode.shortLabel}" },
                fontFamily = NewsreaderFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                color = colors.inkPrimary,
                style = MaterialTheme.typography.titleMedium.copy(lineBreak = LineBreak.Heading),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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

/**
 * Calm static tonal skeleton placeholder shown briefly during local Room hydration
 * (zero neon rainbow shimmer).
 */
@Composable
fun NoteSkeletonCard(
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    LinkSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        strong = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.surfaceSubtle)
                )
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.surfaceSubtle)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.surfaceSubtle)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.surfaceSubtle.copy(alpha = 0.72f))
            )
        }
    }
}

/**
 * Borderless editorial index row sitting directly on the paper/vellum canvas,
 * separated by a quiet 0.8dp hairline rule.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteSummaryRow(
    note: NoteEntity,
    onOpenNote: (Long) -> Unit,
    onVerseClick: (DetectedVerse) -> Unit,
    showDivider: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current

    val snippet = remember(note.body) {
        note.body
            .lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() }
            ?.removePrefix(">> ")
            .orEmpty()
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

    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .tactileScaleClick(pressedScale = 0.99f) { onOpenNote(note.id) }
                .padding(vertical = 16.dp),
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
                    Icon(
                        imageVector = note.mode.icon(),
                        contentDescription = null,
                        tint = colors.accentText,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = note.mode.shortLabel,
                        style = styles.editorialKicker,
                        color = colors.inkMuted
                    )
                    if (note.isPinnedToReflect) {
                        Icon(
                            imageVector = Icons.Outlined.Bookmark,
                            contentDescription = "Saved to A quiet pause",
                            tint = colors.accentText,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Text(
                    text = dateLabel,
                    style = styles.monoMeta,
                    color = colors.inkMuted
                )
            }

            Text(
                text = note.title.ifBlank { "Untitled ${note.mode.shortLabel}" },
                fontFamily = NewsreaderFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                color = colors.inkPrimary,
                style = MaterialTheme.typography.titleMedium.copy(lineBreak = LineBreak.Heading),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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

        if (showDivider) {
            HairlineDivider()
        }
    }
}

@Composable
fun NoteSummaryCard(
    note: NoteEntity,
    onOpenNote: (Long) -> Unit,
    onVerseClick: (DetectedVerse) -> Unit,
    modifier: Modifier = Modifier
) {
    NoteEditorialCard(
        note = note,
        onOpenNote = onOpenNote,
        onVerseClick = onVerseClick,
        modifier = modifier
    )
}

@Composable
fun VersePillChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = colors.surfaceElevated.copy(alpha = if (colors.isGlass) 0.72f else 0.92f),
            border = BorderStroke(0.8.dp, colors.accent.copy(alpha = 0.22f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
}

/**
 * Calm sanctuary line-art empty state — zero cartoon illustrations or boxed icon badges.
 */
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        icon()
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(lineBreak = LineBreak.Heading),
            color = colors.inkPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkMuted,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.accentContainer,
                border = BorderStroke(0.8.dp, colors.accent.copy(alpha = 0.28f)),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .tactileScaleClick(onClick = onAction)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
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
