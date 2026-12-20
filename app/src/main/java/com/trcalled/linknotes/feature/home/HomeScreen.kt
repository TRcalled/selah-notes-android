package com.trcalled.linknotes.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LocalFireDepartment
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.R
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.AppPreferences
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.NoteMode
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.ResolvedReadingMode
import com.trcalled.linknotes.core.ui.EmptyStateCard
import com.trcalled.linknotes.core.ui.GentleRevealText
import com.trcalled.linknotes.core.ui.LinkSurfaceCard
import com.trcalled.linknotes.core.ui.NoteSummaryCard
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 26.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header with L∫NK wordmark, Devotion Streak pill & 1-tap Dim Sanctuary moon toggle
        item(key = "header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = stringResource(id = R.string.app_name),
                        style = styles.wordmark,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "Your quiet space with God",
                        style = styles.subtleLabel,
                        color = colors.inkMuted
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Devotion Streak Pill
                    LinkSurfaceCard(
                        shape = RoundedCornerShape(20.dp),
                        strong = true,
                        tintOverride = if (activeStreakDays > 0) colors.accentContainer else null,
                        modifier = Modifier.tactileScaleClick { onCreateNoteInMode(NoteMode.DEVOTION) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalFireDepartment,
                                contentDescription = "Devotion streak",
                                tint = if (activeStreakDays > 0) colors.onAccentContainer else colors.inkMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (activeStreakDays == 1) "1 day" else "$activeStreakDays days",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (activeStreakDays > 0) colors.onAccentContainer else colors.inkSecondary
                            )
                        }
                    }

                    // 1-tap Dim Sanctuary Mode Toggle
                    LinkSurfaceCard(
                        shape = CircleShape,
                        strong = true,
                        tintOverride = if (isDimMode) colors.accentContainer else null,
                        modifier = Modifier
                            .size(40.dp)
                            .tactileScaleClick(onClick = onToggleDimSanctuary)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDimMode) Icons.Rounded.DarkMode else Icons.Outlined.DarkMode,
                                contentDescription = if (isDimMode) "Turn off Dim Sanctuary Mode" else "Turn on Dim Sanctuary Mode",
                                tint = if (isDimMode) colors.onAccentContainer else colors.inkSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Hero "Remember & Reflect" Card with Gentle Reading Reveal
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

        // 3. Asymmetric 2-Row Bento Grid for the 5 Note Modes
        item(key = "bento_modes_header", contentType = "section_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Start a note",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "Tap any style to open a calm page right away",
                        style = styles.subtleLabel,
                        color = colors.inkMuted
                    )
                }
            }
        }

        item(key = "bento_grid", contentType = "bento_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Row 1: Personal Devotion (wide hero with streak ring) + Church Sermon (featured)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DevotionHeroBentoTile(
                        streakDays = activeStreakDays,
                        onClick = { onCreateNoteInMode(NoteMode.DEVOTION) },
                        modifier = Modifier
                            .weight(1.32f)
                            .height(148.dp)
                    )
                    FeaturedModeBentoTile(
                        mode = NoteMode.SERMON,
                        subtitle = "Speaker, passage & takeaways",
                        onClick = { onCreateNoteInMode(NoteMode.SERMON) },
                        modifier = Modifier
                            .weight(1f)
                            .height(148.dp)
                    )
                }

                // Row 2: 3 compact tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactModeBentoTile(
                        mode = NoteMode.CONFERENCE,
                        onClick = { onCreateNoteInMode(NoteMode.CONFERENCE) },
                        modifier = Modifier.weight(1f)
                    )
                    CompactModeBentoTile(
                        mode = NoteMode.BIBLE_STUDY,
                        onClick = { onCreateNoteInMode(NoteMode.BIBLE_STUDY) },
                        modifier = Modifier.weight(1f)
                    )
                    CompactModeBentoTile(
                        mode = NoteMode.OUTLINE,
                        onClick = { onCreateNoteInMode(NoteMode.OUTLINE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Recent Notes Timeline
        item(key = "recent_header", contentType = "section_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent notes",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )
                if (notes.isNotEmpty()) {
                    Text(
                        text = "${notes.size} saved",
                        style = styles.subtleLabel,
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
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = null,
                            tint = colors.onAccentContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    title = "Ready whenever you are",
                    message = "Your devotions, Sunday sermons, and Bible study reflections will appear right here — safely stored on your phone.",
                    actionLabel = "Write your first devotion",
                    onAction = { onCreateNoteInMode(NoteMode.DEVOTION) }
                )
            }
        } else {
            items(
                items = recentNotes,
                key = { it.id },
                contentType = { "note_card" }
            ) { note ->
                NoteSummaryCard(
                    note = note,
                    onOpenNote = onOpenNote,
                    onVerseClick = onVerseClick
                )
            }
        }
    }
}

@Composable
private fun RememberAndReflectHeroCard(
    item: ReflectCardItem,
    revealEnabled: Boolean,
    revealSpeed: com.trcalled.linknotes.core.theme.RevealSpeed,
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
        shape = RoundedCornerShape(26.dp),
        strong = true,
        shadowElevation = if (colors.isDark) 0.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.accent)
                    )
                    Text(
                        text = "REMEMBER & REFLECT",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.accentText
                    )
                    Text(
                        text = "· ${item.badge}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkMuted
                    )
                }

                if (canShuffle) {
                    Surface(
                        shape = CircleShape,
                        color = colors.surfaceSubtle.copy(alpha = if (colors.isGlass) 0.72f else 1f),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onShuffle)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Shuffle,
                                contentDescription = "Show another reflection",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = item,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(initialAlpha = 1f) togetherWith fadeOut(targetAlpha = 0f)
                    } else {
                        fadeIn() togetherWith fadeOut()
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

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.accentContainer,
                    modifier = Modifier.tactileScaleClick(onClick = onOpen)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (item.linkedNoteId != null) "Open" else if (item.openPrayersTab) "View" else "Reflect",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onAccentContainer
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = colors.onAccentContainer,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DevotionHeroBentoTile(
    streakDays: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val ringProgress = (streakDays % 7).let { if (streakDays > 0 && it == 0) 1f else it / 7f }
        .coerceIn(0f, 1f)

    LinkSurfaceCard(
        modifier = modifier.tactileScaleClick(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        strong = true,
        tintOverride = colors.accentContainer.copy(alpha = if (colors.isGlass) 0.78f else 0.96f),
        borderColorOverride = colors.accent.copy(alpha = 0.28f)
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
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = NoteMode.DEVOTION.icon(),
                        contentDescription = null,
                        tint = colors.onAccentContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Weekly Streak Ring
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .drawWithCache {
                            val stroke = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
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
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onAccentContainer
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Personal\nDevotion",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onAccentContainer,
                    lineHeight = MaterialTheme.typography.titleLarge.lineHeight
                )
                Text(
                    text = "Daily quiet time & prayer",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onAccentContainer.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FeaturedModeBentoTile(
    mode: NoteMode,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current

    LinkSurfaceCard(
        modifier = modifier.tactileScaleClick(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        strong = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = mode.icon(),
                    contentDescription = null,
                    tint = colors.accentText,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = mode.displayName,
                    style = MaterialTheme.typography.titleMedium,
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
private fun CompactModeBentoTile(
    mode: NoteMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current

    LinkSurfaceCard(
        modifier = modifier
            .height(98.dp)
            .tactileScaleClick(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        strong = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.accentContainer.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = mode.icon(),
                    contentDescription = null,
                    tint = colors.onAccentContainer,
                    modifier = Modifier.size(17.dp)
                )
            }

            Text(
                text = mode.shortLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
