package com.trcalled.linknotes.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.AppPreferences
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.NewsreaderFontFamily
import com.trcalled.linknotes.core.theme.READING_MEASURE_MAX_WIDTH
import com.trcalled.linknotes.core.theme.ResolvedReadingMode
import com.trcalled.linknotes.core.theme.RevealSpeed
import com.trcalled.linknotes.core.ui.EmptyStateCard
import com.trcalled.linknotes.core.ui.GentleRevealText
import com.trcalled.linknotes.core.ui.IntegralChapterDivider
import com.trcalled.linknotes.core.ui.LinkEaseOutQuart
import com.trcalled.linknotes.core.ui.LinkIcons
import com.trcalled.linknotes.core.ui.LinkSurfaceCard
import com.trcalled.linknotes.core.ui.LinkWordmark
import com.trcalled.linknotes.core.ui.NoteSummaryRow
import com.trcalled.linknotes.core.ui.VersePillChip
import com.trcalled.linknotes.core.ui.icon
import com.trcalled.linknotes.core.ui.tactileScaleClick

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    preferences: AppPreferences,
    activeStreakDays: Int,
    notes: List<NoteEntity>,
    prayers: List<PrayerEntity>,
    onToggleDimSanctuary: () -> Unit,
    onCreateNoteInMode: (NoteMode) -> Unit,
    onOpenNote: (Long) -> Unit,
    onOpenPrayersTab: () -> Unit,
    onVerseClick: (DetectedVerse) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val reduceMotion = LocalReduceMotion.current
    val isDimMode = colors.resolvedMode == ResolvedReadingMode.AMOLED

    val reflectDeck = remember(notes, prayers) {
        ReflectDeckBuilder.buildDeck(notes, prayers)
    }
    var deckIndex by remember(reflectDeck.size) { mutableIntStateOf(0) }
    val currentReflect = reflectDeck[deckIndex.coerceIn(0, reflectDeck.lastIndex)]
    val recentNotes = remember(notes) { notes.take(10) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = READING_MEASURE_MAX_WIDTH)
                .fillMaxSize()
                .consumeWindowInsets(contentPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Editorial Masthead: custom LinkWordmark + quiet day-streak pill (48dp) + bare 48dp Dim Sanctuary toggle
            item(key = "header", contentType = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        LinkWordmark(fontSize = 25.sp)
                        Text(
                            text = "Your quiet space with God",
                            style = styles.subtleLabel,
                            color = colors.inkMuted
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Quiet day-streak pill (no fire icon, 48dp hit zone)
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .tactileScaleClick { onCreateNoteInMode(NoteMode.DEVOTION) },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (activeStreakDays > 0) colors.accentContainer.copy(alpha = 0.72f) else colors.surface,
                                border = BorderStroke(0.8.dp, if (activeStreakDays > 0) colors.accent.copy(alpha = 0.25f) else colors.outlineSoft.copy(alpha = 0.7f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = LinkIcons.StreakArc,
                                        contentDescription = "Devotion streak",
                                        tint = if (activeStreakDays > 0) colors.onAccentContainer else colors.inkMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (activeStreakDays == 1) "1d" else "${activeStreakDays}d",
                                        style = styles.monoMeta.copy(fontWeight = FontWeight.Medium),
                                        color = if (activeStreakDays > 0) colors.onAccentContainer else colors.inkSecondary
                                    )
                                }
                            }
                        }

                        // Bare circular 48dp Dim Sanctuary toggle (no nested card)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .tactileScaleClick(onClick = onToggleDimSanctuary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDimMode) Icons.Rounded.DarkMode else Icons.Outlined.DarkMode,
                                contentDescription = if (isDimMode) "Turn off Dim Sanctuary Mode" else "Turn on Dim Sanctuary Mode",
                                tint = if (isDimMode) colors.accentText else colors.inkSecondary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            // 2. Quiet Reflection Sheet (Tier 1 tonal surface, no colored dot, subtle text-link CTA)
            item(key = "reflect_hero", contentType = "hero") {
                RememberAndReflectHeroCard(
                    item = currentReflect,
                    revealEnabled = preferences.gentleRevealEnabled,
                    revealSpeed = preferences.revealSpeed,
                    reduceMotion = reduceMotion,
                    canShuffle = reflectDeck.size > 1,
                    onShuffle = {
                        deckIndex = (deckIndex + 1) % reflectDeck.size
                    },
                    onOpen = {
                        when {
                            currentReflect.linkedNoteId != null -> onOpenNote(currentReflect.linkedNoteId)
                            currentReflect.openPrayersTab -> onOpenPrayersTab()
                            else -> onCreateNoteInMode(NoteMode.DEVOTION)
                        }
                    },
                    onVerseClick = onVerseClick
                )
            }

            // 3. Quick Start Modes (clean 2+3 tonal row, zero inner icon-boxes)
            item(key = "bento_modes_header", contentType = "section_header") {
                Text(
                    text = "Start a note",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item(key = "bento_grid", contentType = "bento_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DevotionHeroTile(
                            streakDays = activeStreakDays,
                            onClick = { onCreateNoteInMode(NoteMode.DEVOTION) },
                            modifier = Modifier
                                .weight(1.25f)
                                .height(132.dp)
                        )
                        FeaturedModeTile(
                            mode = NoteMode.SERMON,
                            subtitle = "Speaker, passage & takeaways",
                            onClick = { onCreateNoteInMode(NoteMode.SERMON) },
                            modifier = Modifier
                                .weight(1f)
                                .height(132.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactModeTile(
                            mode = NoteMode.CONFERENCE,
                            onClick = { onCreateNoteInMode(NoteMode.CONFERENCE) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactModeTile(
                            mode = NoteMode.BIBLE_STUDY,
                            onClick = { onCreateNoteInMode(NoteMode.BIBLE_STUDY) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactModeTile(
                            mode = NoteMode.OUTLINE,
                            onClick = { onCreateNoteInMode(NoteMode.OUTLINE) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. Artisanal chapter divider separating launcher from Recent Notes index
            item(key = "chapter_divider", contentType = "divider") {
                IntegralChapterDivider(modifier = Modifier.padding(vertical = 4.dp))
            }

            // 5. Recent Notes Index (borderless hairline-ruled rows directly on canvas)
            item(key = "recent_header", contentType = "section_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Recent notes",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    if (notes.isNotEmpty()) {
                        Text(
                            text = "${notes.size} saved",
                            style = styles.monoMeta,
                            color = colors.inkMuted
                        )
                    }
                }
            }

            if (recentNotes.isEmpty()) {
                item(key = "recent_empty", contentType = "empty_state") {
                    EmptyStateCard(
                        icon = {
                            Icon(
                                imageVector = LinkIcons.BibleStudy,
                                contentDescription = null,
                                tint = colors.accentText,
                                modifier = Modifier.size(28.dp)
                            )
                        },
                        title = "Ready whenever you are",
                        message = "Your devotions, Sunday sermons, and Bible study reflections will appear right here — safely stored on your phone.",
                        actionLabel = "Write your first devotion",
                        onAction = { onCreateNoteInMode(NoteMode.DEVOTION) }
                    )
                }
            } else {
                itemsIndexed(
                    items = recentNotes,
                    key = { _, note -> note.id },
                    contentType = { _, _ -> "note_row" }
                ) { index, note ->
                    NoteSummaryRow(
                        note = note,
                        onOpenNote = onOpenNote,
                        onVerseClick = onVerseClick,
                        showDivider = index < recentNotes.lastIndex
                    )
                }
            }
        }
    }
}

@Composable
private fun RememberAndReflectHeroCard(
    item: ReflectCardItem,
    revealEnabled: Boolean,
    revealSpeed: RevealSpeed,
    reduceMotion: Boolean,
    canShuffle: Boolean,
    onShuffle: () -> Unit,
    onOpen: () -> Unit,
    onVerseClick: (DetectedVerse) -> Unit
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val detectedVerse = remember(item.reference) {
        VerseDetector.detectFirst(item.reference)
    }

    LinkSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        strong = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REMEMBER & REFLECT  ·  ${item.badge.uppercase()}",
                    style = styles.editorialKicker,
                    color = colors.accentText,
                    modifier = Modifier.weight(1f)
                )

                if (canShuffle) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onShuffle),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shuffle,
                            contentDescription = "Show another reflection",
                            tint = colors.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = item,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(initialAlpha = 1f) togetherWith fadeOut(targetAlpha = 0f)
                    } else {
                        fadeIn(tween(220, easing = LinkEaseOutQuart)) togetherWith
                            fadeOut(tween(140, easing = LinkEaseOutQuart))
                    }
                },
                label = "reflect_card_swap"
            ) { current ->
                GentleRevealText(
                    text = "“${current.quote}”",
                    style = styles.scriptureQuote,
                    color = colors.inkPrimary,
                    enabled = revealEnabled,
                    speed = revealSpeed,
                    onRevealCompleteClick = onOpen
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (detectedVerse != null) {
                    VersePillChip(
                        text = detectedVerse.normalizedText,
                        onClick = { onVerseClick(detectedVerse) }
                    )
                } else {
                    Text(
                        text = item.reference,
                        style = styles.scriptureReference,
                        color = colors.accentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                // Subtle editorial text-link CTA (48dp min touch target)
                Row(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .tactileScaleClick(onClick = onOpen)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (item.linkedNoteId != null) "Open" else if (item.openPrayersTab) "View" else "Reflect",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.accentText
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.accentText,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DevotionHeroTile(
    streakDays: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val ringProgress = (streakDays % 7).let { if (streakDays > 0 && it == 0) 1f else it / 7f }
        .coerceIn(0f, 1f)

    LinkSurfaceCard(
        modifier = modifier.tactileScaleClick(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        strong = true,
        tintOverride = colors.accentContainer.copy(alpha = if (colors.isGlass) 0.72f else 0.92f),
        borderColorOverride = colors.accent.copy(alpha = 0.24f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = NoteMode.DEVOTION.icon(),
                    contentDescription = null,
                    tint = colors.onAccentContainer,
                    modifier = Modifier.size(22.dp)
                )

                // Quiet weekly streak ring
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .drawWithCache {
                            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            onDrawBehind {
                                drawArc(
                                    color = colors.onAccentContainer.copy(alpha = 0.16f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke
                                )
                                if (ringProgress > 0f) {
                                    drawArc(
                                        color = colors.accent,
                                        startAngle = -90f,
                                        sweepAngle = 360f * ringProgress,
                                        useCenter = false,
                                        style = stroke
                                    )
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = streakDays.toString(),
                        style = styles.monoMeta.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                        color = colors.onAccentContainer
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Personal\nDevotion",
                    fontFamily = NewsreaderFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 19.sp,
                    lineHeight = 22.sp,
                    color = colors.onAccentContainer
                )
                Text(
                    text = "Daily quiet time",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onAccentContainer.copy(alpha = 0.76f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FeaturedModeTile(
    mode: NoteMode,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current

    LinkSurfaceCard(
        modifier = modifier.tactileScaleClick(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        strong = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = mode.icon(),
                contentDescription = null,
                tint = colors.accentText,
                modifier = Modifier.size(22.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = mode.displayName,
                    fontFamily = NewsreaderFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    color = colors.inkPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CompactModeTile(
    mode: NoteMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current

    LinkSurfaceCard(
        modifier = modifier
            .height(86.dp)
            .tactileScaleClick(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        strong = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = mode.icon(),
                contentDescription = null,
                tint = colors.accentText,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = mode.shortLabel,
                fontFamily = NewsreaderFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.5.sp,
                color = colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
