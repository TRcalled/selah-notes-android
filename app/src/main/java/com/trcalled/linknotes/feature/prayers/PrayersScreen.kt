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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trcalled.linknotes.core.bible.DetectedVerse
import com.trcalled.linknotes.core.bible.VerseDetector
import com.trcalled.linknotes.core.data.NoteEntity
import com.trcalled.linknotes.core.data.PrayerEntity
import com.trcalled.linknotes.core.data.PrayerStatus
import com.trcalled.linknotes.core.theme.LocalLinkColors
import com.trcalled.linknotes.core.theme.LocalLinkTextStyles
import com.trcalled.linknotes.core.theme.LocalReduceMotion
import com.trcalled.linknotes.core.ui.EmptyStateCard
import com.trcalled.linknotes.core.ui.FriendlyDateFormatter
import com.trcalled.linknotes.core.ui.LinkSurfaceCard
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
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    val styles = LocalLinkTextStyles.current
    val reduceMotion = LocalReduceMotion.current

    var selectedTab by rememberSaveable { mutableStateOf(PrayerTab.PRAYING) }
    var testimoniesOnly by rememberSaveable { mutableStateOf(false) }
    var editingPrayer by remember { mutableStateOf<PrayerEntity?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }
    var celebratingPrayer by remember { mutableStateOf<PrayerEntity?>(null) }

    val prayingList = remember(prayers) {
        prayers.filter { it.status == PrayerStatus.PRAYING }
    }
    val answeredList = remember(prayers, testimoniesOnly) {
        prayers.filter { prayer ->
            prayer.status == PrayerStatus.ANSWERED &&
                (!testimoniesOnly || prayer.isTestimony || prayer.testimonyNote.isNotBlank())
        }
    }
    val currentList = if (selectedTab == PrayerTab.PRAYING) prayingList else answeredList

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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + 1-tap Add Prayer button
        item(key = "header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Prayers & Testimonies",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "Hold prayers close and remember every answered one",
                        style = styles.subtleLabel,
                        color = colors.inkMuted
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.accent,
                    modifier = Modifier.tactileScaleClick { showAddSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = colors.onAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onAccent
                        )
                    }
                }
            }
        }

        // Segmented Toggle: Praying | Answered & Testimonies
        item(key = "segmented", contentType = "segmented") {
            LinkSurfaceCard(
                shape = RoundedCornerShape(18.dp),
                strong = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PrayerSegmentButton(
                        label = "Praying (${prayingList.size})",
                        selected = selectedTab == PrayerTab.PRAYING,
                        onClick = { selectedTab = PrayerTab.PRAYING },
                        modifier = Modifier.weight(1f)
                    )
                    PrayerSegmentButton(
                        label = "Answered (${prayers.count { it.status == PrayerStatus.ANSWERED }})",
                        selected = selectedTab == PrayerTab.ANSWERED,
                        onClick = { selectedTab = PrayerTab.ANSWERED },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (selectedTab == PrayerTab.ANSWERED) {
            item(key = "testimony_filter", contentType = "filter") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (testimoniesOnly) colors.accentContainer else colors.surface,
                        border = BorderStroke(1.dp, if (testimoniesOnly) colors.accent else colors.outlineSoft),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { testimoniesOnly = !testimoniesOnly }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = if (testimoniesOnly) colors.onAccentContainer else colors.inkMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Testimonies Only",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (testimoniesOnly) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (testimoniesOnly) colors.onAccentContainer else colors.inkSecondary
                            )
                        }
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
                                imageVector = if (tab == PrayerTab.PRAYING) Icons.Outlined.FavoriteBorder else Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = colors.onAccentContainer,
                                modifier = Modifier.size(24.dp)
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
            items(
                items = currentList,
                key = { it.id },
                contentType = { "prayer_card" }
            ) { prayer ->
                val linkedNote = remember(prayer.noteId, notes) {
                    prayer.noteId?.let { id -> notes.firstOrNull { it.id == id } }
                }
                PrayerCard(
                    prayer = prayer,
                    linkedNoteTitle = linkedNote?.title?.ifBlank { linkedNote.mode.shortLabel },
                    onEdit = { editingPrayer = prayer },
                    onMarkAnsweredClick = { celebratingPrayer = prayer },
                    onReopenClick = { onReopenPrayer(prayer.id) },
                    onOpenNote = { prayer.noteId?.let(onOpenNote) },
                    onVerseClick = onVerseClick
                )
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
private fun PrayerSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLinkColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.surfaceElevated else androidx.compose.ui.graphics.Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) colors.inkPrimary else colors.inkMuted
            )
        }
    }
}

@Composable
private fun PrayerCard(
    prayer: PrayerEntity,
    linkedNoteTitle: String?,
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

    LinkSurfaceCard(
        shape = RoundedCornerShape(22.dp),
        strong = true,
        borderColorOverride = if (isAnswered) colors.accent.copy(alpha = 0.35f) else null,
        modifier = Modifier
            .fillMaxWidth()
            .tactileScaleClick(pressedScale = 0.985f, onClick = onEdit)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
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
                        imageVector = if (isAnswered) Icons.Rounded.CheckCircle else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isAnswered) colors.accent else colors.accentText,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = prayer.title,
                        style = styles.cardTitle,
                        color = colors.inkPrimary
                    )
                }
                Text(
                    text = if (isAnswered && prayer.answeredAtEpochMs != null) {
                        "Answered ${FriendlyDateFormatter.formatRelativeDate(prayer.answeredAtEpochMs)}"
                    } else {
                        FriendlyDateFormatter.formatRelativeDate(prayer.createdAtEpochMs)
                    },
                    style = MaterialTheme.typography.labelSmall,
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

            if (isAnswered && prayer.testimonyNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.accentContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Testimony",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onAccentContainer
                        )
                        Text(
                            text = "“${prayer.testimonyNote}”",
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = colors.onAccentContainer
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
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.surfaceSubtle,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenNote)
                        ) {
                            Text(
                                text = "From: $linkedNoteTitle",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkSecondary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!isAnswered) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.accentContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onMarkAnsweredClick)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.onAccentContainer,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Mark Answered",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onAccentContainer
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceSubtle,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onReopenClick)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Replay,
                                    contentDescription = null,
                                    tint = colors.inkSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Move back",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceSubtle)
                        .clickable(onClick = onEdit),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit prayer",
                        tint = colors.inkMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
