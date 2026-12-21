package com.trcalled.linknotes.feature.prayers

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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.LineBreak
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.data.PrayerStatus
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.theme.NewsreaderFontFamily
import com.trcalled.linknotes.core.theme.READING_MEASURE_MAX_WIDTH
import com.trcalled.linknotes.core.ui.EmptyStateCard
import com.trcalled.linknotes.core.ui.FriendlyDateFormatter
import com.trcalled.linknotes.core.ui.HairlineDivider
import com.trcalled.linknotes.core.ui.LinkIcons
import com.trcalled.linknotes.core.ui.VersePillChip
import com.trcalled.linknotes.core.ui.tactileScaleClick

private enum class PrayerTab { PRAYING, ANSWERED }

@Composable
fun PrayersScreen(
    contentPadding: PaddingValues,
    prayers: List<PrayerEntity>,
    notes: List<NoteEntity>,
    onSavePrayer: (PrayerEntity) -> Unit,
    onMarkAnswered: (prayerId: Long, testimonyNote: String, saveAsTestimony: Boolean) -> Unit,
    onReopenPrayer: (Long) -> Unit,
    onDeletePrayer: (Long) -> Unit,
    onOpenNote: (Long) -> Unit,
    onVerseClick: (DetectedVerse) -> Unit,
    onAtTopChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val reduceMotion = LocalReduceMotion.current
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 36
        }
            .distinctUntilChanged()
            .collect { onAtTopChange(it) }
    }

    val collapseProgress by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 120f).coerceIn(0f, 1f)
        }
    }

    var selectedTab by rememberSaveable { mutableStateOf(PrayerTab.PRAYING) }
    var testimoniesOnly by rememberSaveable { mutableStateOf(false) }
    var editingPrayer by remember { mutableStateOf<PrayerEntity?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }
    var celebratingPrayer by remember { mutableStateOf<PrayerEntity?>(null) }

    val prayingList = remember(prayers) {
        prayers.filter { it.status == PrayerStatus.PRAYING }
    }
    val answeredAllCount = remember(prayers) {
        prayers.count { it.status == PrayerStatus.ANSWERED }
    }
    val answeredList = remember(prayers, testimoniesOnly) {
        prayers.filter { prayer ->
            prayer.status == PrayerStatus.ANSWERED &&
                (!testimoniesOnly || prayer.isTestimony || prayer.testimonyNote.isNotBlank())
        }
    }
    val currentList = if (selectedTab == PrayerTab.PRAYING) prayingList else answeredList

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
                top = contentPadding.calculateTopPadding() + 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Collapsing Editorial Newsreader masthead + 48dp Add tonal button
            item(key = "header", contentType = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = (1f - collapseProgress * 0.9f).coerceIn(0f, 1f)
                            translationY = -collapseProgress * 12.dp.toPx()
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Prayers",
                            style = MaterialTheme.typography.headlineLarge.copy(lineBreak = LineBreak.Heading),
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "Hold prayers close and remember every answered one",
                            style = styles.subtleLabel,
                            color = colors.inkMuted
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.accentContainer,
                        border = BorderStroke(0.8.dp, colors.accent.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .tactileScaleClick { showAddSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = colors.onAccentContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onAccentContainer
                            )
                        }
                    }
                }
            }

            // Quiet hairline underline tabs directly on canvas (no card wrapper)
            item(key = "tabs", contentType = "tabs") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrayerUnderlineTab(
                            label = "Praying · ${prayingList.size}",
                            selected = selectedTab == PrayerTab.PRAYING,
                            onClick = { selectedTab = PrayerTab.PRAYING }
                        )
                        PrayerUnderlineTab(
                            label = "Answered · $answeredAllCount",
                            selected = selectedTab == PrayerTab.ANSWERED,
                            onClick = { selectedTab = PrayerTab.ANSWERED }
                        )
                    }
                    HairlineDivider()
                }
            }

            if (selectedTab == PrayerTab.ANSWERED) {
                item(key = "testimony_filter", contentType = "filter") {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (testimoniesOnly) colors.accentContainer else colors.surface.copy(alpha = 0.65f),
                        border = BorderStroke(0.8.dp, if (testimoniesOnly) colors.accent.copy(alpha = 0.45f) else colors.outlineSoft),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { testimoniesOnly = !testimoniesOnly }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = LinkIcons.TestimonyLamp,
                                contentDescription = null,
                                tint = if (testimoniesOnly) colors.onAccentContainer else colors.inkMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Testimonies only",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (testimoniesOnly) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (testimoniesOnly) colors.onAccentContainer else colors.inkSecondary
                            )
                        }
                    }
                }
            }

            if (currentList.isEmpty()) {
                item(key = "empty_${selectedTab.name}_$testimoniesOnly", contentType = "empty_state") {
                    AnimatedContent(
                        targetState = selectedTab to testimoniesOnly,
                        transitionSpec = {
                            if (reduceMotion) fadeIn(initialAlpha = 1f) togetherWith fadeOut(targetAlpha = 0f)
                            else fadeIn() togetherWith fadeOut()
                        },
                        label = "prayer_empty_swap"
                    ) { (tab, onlyTestimonies) ->
                        EmptyStateCard(
                            icon = {
                                Icon(
                                    imageVector = if (tab == PrayerTab.PRAYING) LinkIcons.NavPrayers else LinkIcons.TestimonyLamp,
                                    contentDescription = null,
                                    tint = colors.accentText,
                                    modifier = Modifier.size(28.dp)
                                )
                            },
                            title = when {
                                tab == PrayerTab.PRAYING -> "A quiet place to pray"
                                onlyTestimonies -> "No testimonies saved yet"
                                else -> "Your answered prayers will live here"
                            },
                            message = when {
                                tab == PrayerTab.PRAYING -> "Add anything on your heart — big or small. Link it to a verse or sermon note whenever you like."
                                onlyTestimonies -> "When a prayer is answered, write a short gratitude note to keep it as a testimony."
                                else -> "Whenever God answers a prayer, mark it answered to celebrate quietly and remember His faithfulness."
                            },
                            actionLabel = if (tab == PrayerTab.PRAYING) "Add a prayer" else null,
                            onAction = if (tab == PrayerTab.PRAYING) ({ showAddSheet = true }) else null
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = currentList,
                    key = { _, prayer -> prayer.id },
                    contentType = { _, _ -> "prayer_row" }
                ) { index, prayer ->
                    val linkedNote = remember(prayer.noteId, notes) {
                        prayer.noteId?.let { id -> notes.firstOrNull { it.id == id } }
                    }
                    PrayerRow(
                        prayer = prayer,
                        linkedNoteTitle = linkedNote?.title?.ifBlank { linkedNote.mode.shortLabel },
                        showDivider = index < currentList.lastIndex,
                        onEdit = { editingPrayer = prayer },
                        onMarkAnsweredClick = { celebratingPrayer = prayer },
                        onReopenClick = { onReopenPrayer(prayer.id) },
                        onOpenNote = { prayer.noteId?.let(onOpenNote) },
                        onVerseClick = onVerseClick
                    )
                }
            }
        }

        // Collapsing compact top bar shown on scroll
        if (collapseProgress > 0.08f) {
            Surface(
                color = colors.background.copy(alpha = (collapseProgress * 0.96f).coerceIn(0f, 0.96f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .graphicsLayer { alpha = collapseProgress }
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = contentPadding.calculateTopPadding() + 8.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Prayers",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "+ Add",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accentText,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showAddSheet = true }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                    HairlineDivider(alpha = collapseProgress)
                }
            }
        }
    }

    if (showAddSheet) {
        PrayerEditorBottomSheet(
            availableNotes = notes,
            onSave = onSavePrayer,
            onDismiss = { showAddSheet = false }
        )
    }

    editingPrayer?.let { target ->
        PrayerEditorBottomSheet(
            existing = target,
            availableNotes = notes,
            onSave = onSavePrayer,
            onDelete = onDeletePrayer,
            onDismiss = { editingPrayer = null }
        )
    }

    celebratingPrayer?.let { target ->
        SanctuaryCelebrationDialog(
            prayer = target,
            onConfirmAnswered = { testimony, saveAsTestimony ->
                onMarkAnswered(target.id, testimony, saveAsTestimony)
                celebratingPrayer = null
                selectedTab = PrayerTab.ANSWERED
            },
            onDismiss = { celebratingPrayer = null }
        )
    }
}

@Composable
private fun PrayerUnderlineTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLinkColors.current
    Column(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) colors.inkPrimary else colors.inkMuted,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(2.dp)
                .background(if (selected) colors.accent else Color.Transparent)
        )
    }
}

@Composable
private fun PrayerRow(
    prayer: PrayerEntity,
    linkedNoteTitle: String?,
    showDivider: Boolean,
    onEdit: () -> Unit,
    onMarkAnsweredClick: () -> Unit,
    onReopenClick: () -> Unit,
    onOpenNote: () -> Unit,
    onVerseClick: (DetectedVerse) -> Unit
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val isAnswered = prayer.status == PrayerStatus.ANSWERED
    val detectedVerse = remember(prayer.linkedVerseRef) {
        VerseDetector.detectFirst(prayer.linkedVerseRef)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .tactileScaleClick(pressedScale = 0.99f, onClick = onEdit)
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isAnswered) Icons.Rounded.CheckCircle else LinkIcons.NavPrayers,
                        contentDescription = null,
                        tint = if (isAnswered) colors.accent else colors.accentText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = prayer.title,
                        fontFamily = NewsreaderFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        color = colors.inkPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isAnswered && prayer.answeredAtEpochMs != null) {
                        FriendlyDateFormatter.formatRelativeDate(prayer.answeredAtEpochMs)
                    } else {
                        FriendlyDateFormatter.formatRelativeDate(prayer.createdAtEpochMs)
                    },
                    style = styles.monoMeta,
                    color = colors.inkMuted
                )
            }

            if (prayer.details.isNotBlank()) {
                Text(
                    text = prayer.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            }

            // Editorial blockquote testimony directly on canvas (2dp accent left bar, no nested box)
            if (isAnswered && prayer.testimonyNote.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(start = 4.dp, top = 2.dp, bottom = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(colors.accent.copy(alpha = 0.72f))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Testimony",
                            style = styles.editorialKicker,
                            color = colors.accentText
                        )
                        Text(
                            text = "“${prayer.testimonyNote}”",
                            style = styles.scriptureQuote.copy(fontSize = 15.5.sp, lineHeight = 23.sp),
                            fontStyle = FontStyle.Italic,
                            color = colors.inkPrimary
                        )
                    }
                }
            }

            if (detectedVerse != null || linkedNoteTitle != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (detectedVerse != null) {
                        VersePillChip(
                            text = detectedVerse.normalizedText,
                            onClick = { onVerseClick(detectedVerse) }
                        )
                    }
                    if (linkedNoteTitle != null) {
                        Text(
                            text = "From: $linkedNoteTitle",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkMuted,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenNote)
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isAnswered) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onMarkAnsweredClick)
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = colors.accentText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Mark answered",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = colors.accentText
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onReopenClick)
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Replay,
                            contentDescription = null,
                            tint = colors.inkMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Move back",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.inkSecondary
                        )
                    }
                }

                // Strict 48×48dp edit touch target
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit prayer",
                        tint = colors.inkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (showDivider) {
            HairlineDivider()
        }
    }
}
