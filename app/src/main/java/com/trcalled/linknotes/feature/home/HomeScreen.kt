package com.trcalled.linknotes.feature.home

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.RandomBibleVerse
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
import com.trcalled.linknotes.core.theme.RevealSpeed
import com.trcalled.linknotes.core.ui.EmptyStateCard
import com.trcalled.linknotes.core.ui.GentleRevealText
import com.trcalled.linknotes.core.ui.HorizonTimeGlyph
import com.trcalled.linknotes.core.ui.IntegralChapterDivider
import com.trcalled.linknotes.core.ui.LinkEaseOutQuart
import com.trcalled.linknotes.core.ui.LinkIcons
import com.trcalled.linknotes.core.ui.LinkIntegralMark
import com.trcalled.linknotes.core.ui.LinkSurfaceCard
import com.trcalled.linknotes.core.ui.LinkWordmark
import com.trcalled.linknotes.core.ui.ModeCornerWatermark
import com.trcalled.linknotes.core.ui.NoteEditorialCard
import com.trcalled.linknotes.core.ui.NoteSkeletonCard
import com.trcalled.linknotes.core.ui.icon
import com.trcalled.linknotes.core.ui.tactileScaleClick
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    preferences: AppPreferences,
    activeStreakDays: Int,
    notes: List<NoteEntity>,
    prayers: List<PrayerEntity>,
    isInitialLoading: Boolean,
    cachedLiveVerses: List<RandomBibleVerse>,
    lastShownReflectId: String?,
    onRecordShownReflectId: (String) -> Unit,
    onFetchFreshLiveVerse: () -> Unit,
    onSaveVerseToReflect: (reference: String, quote: String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onCreateNoteInMode: (NoteMode) -> Unit,
    onOpenNote: (Long) -> Unit,
    onOpenPrayersTab: () -> Unit,
    onVerseClick: (DetectedVerse) -> Unit,
    onAtTopChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val reduceMotion = LocalReduceMotion.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 36
        }
            .distinctUntilChanged()
            .collect { onAtTopChange(it) }
    }

    val timeGreeting = remember {
        val hour = LocalTime.now().hour
        when (hour) {
            in 5..11 -> "Morning stillness" to false
            in 12..17 -> "Afternoon grace" to false
            else -> "Evening rest" to true
        }
    }

    val reflectDeck = remember(notes, prayers, cachedLiveVerses) {
        ReflectDeckBuilder.buildDeck(
            notes = notes,
            prayers = prayers,
            cachedLiveVerses = cachedLiveVerses,
            lastShownId = lastShownReflectId
        )
    }
    var deckIndex by remember(reflectDeck.size) { mutableIntStateOf(0) }
    val currentReflect = reflectDeck[deckIndex.coerceIn(0, reflectDeck.lastIndex)]

    LaunchedEffect(currentReflect.id) {
        onRecordShownReflectId(currentReflect.id)
    }

    val today = remember { LocalDate.now() }
    val todayDevotion by remember(notes, today) {
        derivedStateOf {
            notes.firstOrNull { note ->
                note.mode == NoteMode.DEVOTION &&
                    note.updatedAtEpochMs > 0L &&
                    Instant.ofEpochMilli(note.updatedAtEpochMs)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate() == today
            }
        }
    }
    val weekStart = remember(today) {
        today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
    val devotionByDate = remember(notes) {
        notes
            .filter { it.mode == NoteMode.DEVOTION && it.updatedAtEpochMs > 0L }
            .associateBy {
                Instant.ofEpochMilli(it.updatedAtEpochMs)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
            }
    }
    val recentNotes = remember(notes) { notes.take(8) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = READING_MEASURE_MAX_WIDTH)
                .fillMaxSize()
                .consumeWindowInsets(contentPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Living Time-of-Day Sanctuary Header (Theme toggle moved into Settings)
            item(key = "header", contentType = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        LinkWordmark(fontSize = 26.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HorizonTimeGlyph(
                                isEvening = timeGreeting.second,
                                tint = colors.accentText,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = timeGreeting.first,
                                style = styles.subtleLabel,
                                color = colors.inkMuted
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .tactileScaleClick(onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenSearch()
                                }),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search Library",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .tactileScaleClick(onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenSettings()
                                }),
                            contentAlignment = Alignment.Center
                        ) {
                            val initials = preferences.userName.trim()
                                .split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.take(1).uppercase() }
                            if (initials.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceElevated)
                                        .border(0.8.dp, colors.outlineSoft, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        style = styles.monoMeta,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.accentText
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "Profile and Settings",
                                    tint = colors.inkSecondary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Compact "A quiet pause" Editorial Card with corner ∫ watermark & filled primary Reflect button
            item(key = "reflect_hero", contentType = "hero") {
                QuietPauseCard(
                    item = currentReflect,
                    revealEnabled = preferences.gentleRevealEnabled,
                    revealSpeed = preferences.revealSpeed,
                    reduceMotion = reduceMotion,
                    canShuffle = reflectDeck.size > 1,
                    onShuffle = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        deckIndex = (deckIndex + 1) % reflectDeck.size
                        // Quietly refresh a live random BSB verse in the background every few shuffles
                        if (deckIndex % 3 == 0) {
                            onFetchFreshLiveVerse()
                        }
                    },
                    onSave = {
                        onSaveVerseToReflect(currentReflect.reference, currentReflect.quote)
                    },
                    onShare = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val shareText = "“${currentReflect.quote}”\n— ${currentReflect.reference} (${currentReflect.sourceLabel})\n\nShared from L∫NK"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "Share reflection"))
                        }
                    },
                    onReflect = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        when {
                            currentReflect.linkedNoteId != null -> onOpenNote(currentReflect.linkedNoteId)
                            currentReflect.openPrayersTab -> onOpenPrayersTab()
                            else -> onCreateNoteInMode(NoteMode.DEVOTION)
                        }
                    },
                    onVerseClick = onVerseClick
                )
            }

            // 3. Full-Width Personal Devotion Card with 7-day Sanctuary Rhythm dot strip
            item(key = "personal_devotion", contentType = "devotion_card") {
                PersonalDevotionPrimaryCard(
                    todayDevotion = todayDevotion,
                    streakDays = activeStreakDays,
                    weekStart = weekStart,
                    today = today,
                    devotionByDate = devotionByDate,
                    onOpenOrStartToday = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val existing = todayDevotion
                        if (existing != null) onOpenNote(existing.id)
                        else onCreateNoteInMode(NoteMode.DEVOTION)
                    },
                    onOpenDayDevotion = { note ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenNote(note.id)
                    }
                )
            }

            // 4. Symmetrical 2×2 Mode Studio Grid (identical heights + 1.5dp corner watermarks)
            item(key = "mode_studio_grid", contentType = "mode_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModeStudioTile(
                            mode = NoteMode.SERMON,
                            subtitle = "Speaker, passage & notes",
                            onClick = { onCreateNoteInMode(NoteMode.SERMON) },
                            modifier = Modifier
                                .weight(1f)
                                .height(126.dp)
                        )
                        ModeStudioTile(
                            mode = NoteMode.CONFERENCE,
                            subtitle = "Fast live session capture",
                            onClick = { onCreateNoteInMode(NoteMode.CONFERENCE) },
                            modifier = Modifier
                                .weight(1f)
                                .height(126.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModeStudioTile(
                            mode = NoteMode.BIBLE_STUDY,
                            subtitle = "Context & group insights",
                            onClick = { onCreateNoteInMode(NoteMode.BIBLE_STUDY) },
                            modifier = Modifier
                                .weight(1f)
                                .height(126.dp)
                        )
                        ModeStudioTile(
                            mode = NoteMode.OUTLINE,
                            subtitle = "Teaching points & verses",
                            onClick = { onCreateNoteInMode(NoteMode.OUTLINE) },
                            modifier = Modifier
                                .weight(1f)
                                .height(126.dp)
                        )
                    }
                }
            }

            // 5. Artisanal Chapter Divider (max 1 on Home)
            item(key = "chapter_divider", contentType = "divider") {
                IntegralChapterDivider(modifier = Modifier.padding(vertical = 2.dp))
            }

            // 6. Recent Notes Section (real editorial cards + calm empty state)
            item(key = "recent_header", contentType = "section_header") {
                Text(
                    text = "Recent notes",
                    style = MaterialTheme.typography.titleLarge.copy(lineBreak = LineBreak.Heading),
                    color = colors.inkPrimary
                )
            }

            if (isInitialLoading) {
                items(count = 2, key = { "skeleton_$it" }, contentType = { "skeleton" }) {
                    NoteSkeletonCard()
                }
            } else if (recentNotes.isEmpty()) {
                item(key = "recent_empty", contentType = "empty_state") {
                    EmptyStateCard(
                        icon = {
                            Icon(
                                imageVector = LinkIcons.BibleStudy,
                                contentDescription = null,
                                tint = colors.inkMuted,
                                modifier = Modifier.size(28.dp)
                            )
                        },
                        title = "Your quiet notes will live here",
                        message = "Capture a devotion, Sunday sermon, or Bible study anytime — stored privately on your phone.",
                        actionLabel = "Write your first devotion",
                        onAction = { onCreateNoteInMode(NoteMode.DEVOTION) }
                    )
                }
            } else {
                items(
                    items = recentNotes,
                    key = { note -> note.id },
                    contentType = { "note_card" }
                ) { note ->
                    NoteEditorialCard(
                        note = note,
                        onOpenNote = onOpenNote,
                        onVerseClick = onVerseClick
                    )
                }
            }
        }
    }
}

@Composable
private fun QuietPauseCard(
    item: ReflectCardItem,
    revealEnabled: Boolean,
    revealSpeed: RevealSpeed,
    reduceMotion: Boolean,
    canShuffle: Boolean,
    onShuffle: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onReflect: () -> Unit,
    onVerseClick: (DetectedVerse) -> Unit
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val detectedVerse = remember(item.reference) {
        VerseDetector.detectFirst(item.reference)
    }
    var expanded by remember(item.id) { mutableStateOf(false) }

    val warmTint = if (colors.isDark) {
        colors.surfaceElevated
    } else {
        Color(0xFFF6F0E6)
    }

    LinkSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(220, easing = LinkEaseOutQuart)),
        shape = RoundedCornerShape(20.dp),
        strong = true,
        tintOverride = warmTint,
        borderColorOverride = if (colors.isDark) {
            colors.inkPrimary.copy(alpha = 0.09f)
        } else {
            colors.outlineSoft
        }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Delicate corner ∫ calligraphic watermark
            LinkIntegralMark(
                color = colors.accent.copy(alpha = if (colors.isDark) 0.085f else 0.07f),
                showBead = false,
                strokeScale = 1.25f,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-10).dp, y = 10.dp)
                    .size(width = 58.dp, height = 112.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header row: "A quiet pause" + compact Shuffle action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.badge,
                        style = styles.editorialKicker,
                        color = colors.inkMuted
                    )

                    if (canShuffle) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onShuffle),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shuffle,
                                contentDescription = "Show another verse",
                                tint = colors.inkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Compact Scripture quote (tap to expand if > 4 lines)
                AnimatedContent(
                    targetState = item,
                    transitionSpec = {
                        if (reduceMotion) {
                            fadeIn(initialAlpha = 1f) togetherWith fadeOut(targetAlpha = 0f)
                        } else {
                            fadeIn(tween(260, easing = LinkEaseOutQuart)) togetherWith
                                fadeOut(tween(150, easing = LinkEaseOutQuart))
                        }
                    },
                    label = "quiet_pause_swap"
                ) { current ->
                    GentleRevealText(
                        text = "“${current.quote}”",
                        style = styles.scriptureQuote.copy(fontSize = 16.5.sp, lineHeight = 25.sp),
                        color = colors.inkPrimary,
                        enabled = revealEnabled,
                        speed = revealSpeed,
                        maxLines = if (expanded) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis,
                        onRevealCompleteClick = { expanded = !expanded }
                    )
                }

                // Footer: source label (BSB / Saved note / Testimony) + reference + Save/Share + filled primary Reflect button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.sourceLabel,
                            style = styles.monoMeta,
                            color = colors.inkMuted,
                            maxLines = 1
                        )
                        Text(
                            text = detectedVerse?.normalizedText ?: item.reference,
                            style = styles.scriptureReference,
                            color = colors.accentText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = detectedVerse != null) {
                                    detectedVerse?.let(onVerseClick)
                                }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (item.linkedNoteId == null && !item.openPrayersTab) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onSave),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Save verse",
                                    tint = colors.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onShare),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share reflection",
                                tint = colors.inkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.size(2.dp))
                        // Single filled primary CTA on Home
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.accent,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .tactileScaleClick(onClick = onReflect)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when {
                                        item.linkedNoteId != null -> "Open"
                                        item.openPrayersTab -> "View"
                                        else -> "Reflect"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalDevotionPrimaryCard(
    todayDevotion: NoteEntity?,
    streakDays: Int,
    weekStart: LocalDate,
    today: LocalDate,
    devotionByDate: Map<LocalDate, NoteEntity>,
    onOpenOrStartToday: () -> Unit,
    onOpenDayDevotion: (NoteEntity) -> Unit
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current

    val todayExcerpt = remember(todayDevotion) {
        todayDevotion?.body
            ?.lineSequence()
            ?.map { it.trim() }
            ?.firstOrNull { it.isNotEmpty() }
            ?.removePrefix(">> ")
            ?: todayDevotion?.title.orEmpty()
    }

    val dayLabels = remember { listOf("M", "T", "W", "T", "F", "S", "S") }

    LinkSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .tactileScaleClick(pressedScale = 0.985f, onClick = onOpenOrStartToday),
        shape = RoundedCornerShape(20.dp),
        strong = false
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            ModeCornerWatermark(
                mode = NoteMode.DEVOTION,
                tint = colors.accent.copy(alpha = if (colors.isDark) 0.08f else 0.065f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-10).dp, y = 8.dp)
                    .size(72.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = NoteMode.DEVOTION.icon(),
                            contentDescription = null,
                            tint = colors.accentText,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (todayDevotion != null) "Continue today's devotion" else "Personal Devotion",
                                fontFamily = NewsreaderFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 19.sp,
                                lineHeight = 24.sp,
                                color = colors.inkPrimary,
                                style = MaterialTheme.typography.titleMedium.copy(lineBreak = LineBreak.Heading),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (todayDevotion != null && todayExcerpt.isNotBlank()) {
                                    todayExcerpt
                                } else {
                                    "Scripture, reflection, and prayer"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Text(
                        text = when {
                            streakDays <= 0 -> "Begin today"
                            streakDays == 1 -> "1 day"
                            else -> "$streakDays days"
                        },
                        style = styles.monoMeta,
                        color = colors.inkMuted,
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                    )
                }

                // Interactive 7-day Sanctuary Rhythm dot strip (M T W T F S S)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dayLabels.forEachIndexed { index, label ->
                        val date = weekStart.plusDays(index.toLong())
                        val noteForDay = devotionByDate[date]
                        val isToday = date == today
                        val completed = noteForDay != null
                        val isFuture = date.isAfter(today)

                        Column(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 36.dp, minHeight = 36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = completed || isToday) {
                                    if (noteForDay != null) onOpenDayDevotion(noteForDay)
                                    else if (isToday) onOpenOrStartToday()
                                }
                                .semantics {
                                    contentDescription = "$label devotion ${if (completed) "completed" else if (isToday) "today" else "not started"}"
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = label,
                                style = styles.monoMeta.copy(fontSize = 11.sp),
                                color = when {
                                    isToday -> colors.accentText
                                    completed -> colors.inkSecondary
                                    else -> colors.inkMuted.copy(alpha = if (isFuture) 0.5f else 0.78f)
                                }
                            )
                            Box(
                                modifier = Modifier
                                    .size(if (isToday) 9.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            completed -> colors.accent
                                            isToday -> colors.accentContainer
                                            else -> colors.surfaceSubtle
                                        }
                                    )
                                    .then(
                                        if (isToday && !completed) {
                                            Modifier.border(1.2.dp, colors.accent.copy(alpha = 0.7f), CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeStudioTile(
    mode: NoteMode,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current

    LinkSurfaceCard(
        modifier = modifier.tactileScaleClick(pressedScale = 0.98f, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        strong = false
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Delicate 1.5dp architectural corner watermark
            ModeCornerWatermark(
                mode = mode,
                tint = colors.accent.copy(alpha = if (colors.isDark) 0.085f else 0.068f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-6).dp, y = 4.dp)
                    .size(56.dp)
            )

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
                    modifier = Modifier.size(20.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = mode.displayName,
                        fontFamily = NewsreaderFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        color = colors.inkPrimary,
                        style = MaterialTheme.typography.titleMedium.copy(lineBreak = LineBreak.Heading),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
